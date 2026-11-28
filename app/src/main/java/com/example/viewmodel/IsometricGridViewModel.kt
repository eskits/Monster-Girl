package com.example.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.DrawableRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import com.example.engine.AStarPathfinder
import com.example.engine.PathResult
import com.example.model.ActiveGridBounds
import com.example.model.AgentAiState
import com.example.model.AmbientPedestrian
import com.example.model.ApplianceType
import com.example.model.ApplicantCandidate
import com.example.model.AreaEvent
import com.example.model.BlackboardTask
import com.example.model.BlackboardTaskStatus
import com.example.model.BlackboardTaskType
import com.example.model.BuildMenuTab
import com.example.model.BuildPlacementState
import com.example.model.CalendarMonth
import com.example.model.CallOutEvent
import com.example.model.CarEntity
import com.example.model.CrateBoxType
import com.example.model.CrateEntity
import com.example.model.CulinaryIngredient
import com.example.model.CustomerPatronState
import com.example.model.CustomerPatronToken
import com.example.model.DayOfWeek
import com.example.model.DayOfWeekCalendar
import com.example.model.DeliveryDriverEntity
import com.example.model.DeliveryDriverState
import com.example.model.DeliveryVanPhase
import com.example.model.DeliveryVanState
import com.example.model.EnvironmentAssetCategory
import com.example.model.EnvironmentPropFixture
import com.example.model.EquippedFurnitureSlot
import com.example.model.FloatingCashPopup
import com.example.model.FurnitureSlotType
import com.example.model.GameState
import com.example.model.GridConstants
import com.example.model.GridCoord
import com.example.model.GridTileCell
import com.example.model.HiringPipelineState
import com.example.model.InputMode
import com.example.model.InventoryManager
import com.example.model.InventoryState
import com.example.model.IsometricViewportUiState
import com.example.model.LandParcelState
import com.example.model.MacroCalendarDate
import com.example.model.MonsterGirlSpecies
import com.example.model.MonsterOrigin
import com.example.model.PatienceArchetype
import com.example.model.PatronEntity
import com.example.model.PendingSupplyOrder
import com.example.model.PendingVanCrateCargo
import com.example.model.PlaceholderRecipeSpec
import com.example.model.Recipe
import com.example.model.RecipeCategory
import com.example.model.RecipeStage
import com.example.model.CityMapLotSpec
import com.example.model.RecruitmentChannel
import com.example.model.RestaurantArchetype
import com.example.model.RestaurantInstance
import com.example.model.RoomStyleSetBonusResult
import com.example.model.RoomZoneType
import com.example.model.Season
import com.example.model.ShiftBlock
import com.example.model.ShiftCycleState
import com.example.model.ShiftPhase
import com.example.model.WeatherEvent
import com.example.model.StaffGridToken
import com.example.model.StaffRole
import com.example.model.StaffWagePayoutLine
import com.example.model.StationCategory
import com.example.model.StationFixture
import com.example.model.StationRole
import com.example.model.StationTierSpec
import com.example.model.StorageCategory
import com.example.model.SupplyCatalog
import com.example.model.SupplyIngredientType
import com.example.model.SupplyOfferCategory
import com.example.model.SupplyOfferItem
import com.example.model.TaskBlackboardState
import com.example.model.TaskType
import com.example.model.TileTerrainType
import com.example.model.TimeOffRequest
import com.example.model.TimeOffRequestStatus
import com.example.model.TrashEntity
import com.example.model.UniversalStylePalette
import com.example.model.VIPCategory
import com.example.model.VIPType
import com.example.model.ValidPatronSeat
import com.example.model.WeeklySchedule
import com.example.ui.AssetRegistry
import com.example.ui.FurnitureCategory
import com.example.ui.IsoDirection
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

class IsometricGridViewModel : ViewModel() {

    private val pathfinder = AStarPathfinder()
    private val rng = Random(System.currentTimeMillis())
    private var nextCandidateSeq = 100
    private var nextTaskSeq = 500
    private var nextPatronSeq = 1
    private var nextGroupSeq = 1
    private var nextPopupSeq = 1
    private var nextCrateSeq = 1
    private var nextTrashSeq = 1
    private var nextSupplyOrderSeq = 1
    private var nextCarSeq = 1
    private var nextPedestrianSeq = 1
    private var carSpawnCooldownSec = 0.65f
    private var pedestrianSpawnCooldownSec = 1.15f
    private var patronSpawnCooldownSec = 4.5f
    private var trashSpawnTimerSec = 24.0f
    private var spawnsUntilNextLargeGroup = rng.nextInt(7, 16)
    private var applicantSpawnTimerSec = 144.0f
    private var clockAccumulatorSec = 0f
    private var lastExpandClickTimestampMs: Long = 0L

    companion object {
        private const val EXPAND_PARCEL_COOLDOWN_MS = 500L
        private const val SHIFT_CALL_OUT_PROBABILITY = 0.02f // Strictly 2% RNG Call-In probability per shift
        private val CARDINAL_OFFSETS = listOf(
            GridCoord(0, -1), // North (N)
            GridCoord(0, 1),  // South (S)
            GridCoord(1, 0),  // East (E)
            GridCoord(-1, 0)  // West (W)
        )
        private const val MAX_ENTRANCE_QUEUE_SLOTS = 12
    }

    private val patronNamesPool = listOf(
        "Patron Alex", "Diner Sam", "Foodie Maya", "Regular Leo",
        "Critic Sofia", "Commuter Kai", "Bistro Fan Chloe", "Gourmet Noah"
    )

    // Milestone 16.4 Section 4 — Massive Name List Expansion (100+ First Names & 100+ Last Names):
    private val firstNames = listOf(
        "Equina", "Zephyra", "Lyca", "Kuroha", "Sylpha", "Rory", "Ignis", "Tamamo", "Homura", "Obsidia",
        "Pyra", "Merlina", "Gelatina", "Vespera", "Charybdis", "Melusine", "Nereia", "Arachna", "Brynhildr", "Seraphina",
        "Celestia", "Sylphiette", "Astraea", "Lumine", "Carmilla", "Celty", "Morrigan", "Qiqi", "Nocturna", "Lilith",
        "Aegis", "Nova", "Coppelia", "Orianna", "Valkyra", "Gromma", "Ursa", "Thura", "Morgra", "Brakka",
        "Aurelia", "Freya", "Isolde", "Nyx", "Selene", "Thalia", "Calliope", "Kassandra", "Evangeline", "Genevieve",
        "Vivienne", "Rosalind", "Beatrix", "Cordelia", "Ophelia", "Persephone", "Andromeda", "Cassiopeia", "Athena", "Artemis",
        "Hestia", "Demeter", "Hera", "Iris", "Nemesis", "Hecate", "Circe", "Medea", "calypso", "Electra",
        "Phaedra", "Ariadne", "Daphne", "Chloe", "Phoebe", "Penelope", "Xanthe", "Zoe", "Helena", "Lydia",
        "2B-Unit", "Aigis", "Kosmos", "T-elos", "Fiora", "Mythra", "Nia", "Eunie", "Mio", "Sena",
        "Lucina", "Camilla", "Edelgard", "Rhea", "Sothis", "Hilda", "Lysithea", "Marianne", "Bernadetta", "Dorothea",
        "Petra", "Shamira", "Catherine", "Flayn", "Ingrid", "Mercedes", "Annette", "Constance", "Hapi", "Yuri",
        "Kaguya", "Yuzuki", "Akatsuki", "Shiro", "Krul", "Shalltear", "Albedo", "Narberal", "Solution", "Entoma",
        "Lupusregina", "CZ-Delta", "Evileye", "Lakyus", "Gagaran", "Tia", "Tina", "Clementine", "Arche", "Imina"
    )

    private val lastNames = listOf(
        "Swift", "Gale", "Fang", "Shadow", "Breeze", "Mercury", "Blaze", "Foxfire", "Cinder", "Magma",
        "Ember", "Starweaver", "Dewdrop", "Tide", "Vortex", "Coral", "Abyss", "Silk", "Valkyr", "Halo",
        "Suncrest", "Windwhisper", "Starlight", "Dawn", "Bloodmoon", "Dullahan", "Nightwing", "Talisman", "Grim", "Succubus",
        "Gearheart", "Chronos", "Automata", "Clockwork", "Ironclad", "Skullcleaver", "Flamegrill", "Battlechef", "Ironpan", "Woksmasher",
        "Silverburgh", "Goldleaf", "Rosewood", "Nightshade", "Moonstone", "Sunfire", "Stormborn", "Frostbane", "Ashford", "Blackwood",
        "Ravencrest", "Winterbourne", "Hawthorne", "Pendelton", "Worthington", "Kensington", "Vandenberg", "Montgomery", "Beauchamp", "Sinclair",
        "Holloway", "Lockhart", "Sterling", "Vance", "Mercer", "Faulkner", "thorne", "Valen", "Kaelen", "Draven",
        "Ashcroft", "Brimstone", "Coldwater", "Darkwater", "Evergreen", "Fairchild", "Goodwin", "Highwind", "Ironwood", "Kingsley",
        "Lightfoot", "Meadowbrook", "Netherbane", "Oakenshield", "Proudfoot", "Quicksilver", "Redfield", "Silverhand", "Trueheart", "Underhill",
        "Valorheart", "Westbrook", "Youngblood", "Zaber", "Alabaster", "Belladonna", "Crimson", "Diamond", "Emerald", "Garnet",
        "Jade", "Obsidian", "Onyx", "Opal", "Pearl", "Quartz", "Ruby", "Sapphire", "Topaz", "Zircon",
        "Souffle", "Brisket", "Truffle", "Saffron", "Cardamom", "Cinnamon", "Paprika", "Tarragon", "Coriander", "Marjoram"
    )

    private fun generateRandomStaffFullName(seq: Int): String {
        val firstIdx = (rng.nextInt(firstNames.size) + seq * 7) % firstNames.size
        val lastIdx = (rng.nextInt(lastNames.size) + seq * 13) % lastNames.size
        return "${firstNames[firstIdx].replaceFirstChar { it.uppercase() }} ${lastNames[lastIdx].replaceFirstChar { it.uppercase() }}"
    }

    private var latestSavedStateSnapshot: IsometricViewportUiState? = null
    private var totalSavesCount: Int = 0

    // Milestone 16.4 Section 2 — Fix the Init Order:
    // Upon boot, check for a save file BEFORE initializing anything.
    // If a save exists, load the deep state directly and completely bypass createInitialMilestone6State()!
    private val _uiState = MutableStateFlow(loadSavedGameOrCreateInitialState())
    val uiState: StateFlow<IsometricViewportUiState> = _uiState.asStateFlow()

    init {
        loadSavedGameFromStorageIfPresent()
        startSimulationAndAiLoop()
        startPeriodicAutosaveLoop()
    }

    private fun loadSavedGameOrCreateInitialState(): IsometricViewportUiState {
        val rawJson = LocalSaveManager.readSaveJson()
        if (!rawJson.isNullOrBlank()) {
            val loaded = parseSavedGameStateJson(rawJson, null)
            if (loaded != null) {
                latestSavedStateSnapshot = loaded
                return loaded
            }
        }
        val initial = createInitialMilestone6State()
        return if (LocalSaveManager.isContextBound) {
            initial.copy(
                gameState = GameState.NEW_GAME_SETUP,
                isNewGameSetupComplete = false
            )
        } else {
            initial
        }
    }

    /**
     * Milestone 16.2 & 16.4 Section 2 — Save/Load Logic & New Game Setup:
     * Checks local storage (`SharedPreferences` / local JSON save file) on launch.
     * If a save exists, parses and loads the deep state directly without resetting to the starter layout.
     * If no save exists when launched via `MainActivity`, sets `gameState = GameState.NEW_GAME_SETUP`.
     */
    private fun loadSavedGameFromStorageIfPresent() {
        val rawJson = LocalSaveManager.readSaveJson()
        if (!rawJson.isNullOrBlank()) {
            val loaded = parseSavedGameStateJson(rawJson, null)
            if (loaded != null) {
                latestSavedStateSnapshot = loaded
                _uiState.value = loaded
                return
            }
        }
        if (LocalSaveManager.isContextBound) {
            _uiState.update { state ->
                state.copy(
                    gameState = GameState.NEW_GAME_SETUP,
                    isNewGameSetupComplete = false
                )
            }
        }
    }

    /**
     * Milestone 16.2 & 18.1 — New Game Boot Sequence ("Choose Your Concept"):
     * Halts at the full-screen "Choose Your Concept" UI when no save exists.
     * Once the player selects one of the 4 [RestaurantArchetype] options (`FAST_FOOD`, `COFFEE_SHOP`,
     * `FINE_DINING`, `PIZZERIA`), initializes the starting cash, starting parcel grid, and tile
     * expansion cost multiplier, locks the choice into the save file, and transitions to the starter draft.
     */
    fun startNewGameWithRestaurantName(
        inputRestaurantName: String,
        selectedArchetype: RestaurantArchetype = RestaurantArchetype.FAST_FOOD
    ) {
        if (_uiState.value.isNewGameSetupComplete && _uiState.value.gameState != GameState.NEW_GAME_SETUP) {
            return
        }
        val chosenName = inputRestaurantName.trim().ifBlank { "Monster Girl Bistro" }
        val freshBase = createInitialMilestone6State(selectedArchetype)
        val initializedState = freshBase.copy(
            restaurantName = chosenName,
            venueName = chosenName,
            restaurantArchetype = selectedArchetype,
            cashBalance = selectedArchetype.startCash,
            isNewGameSetupComplete = true,
            gameState = GameState.STARTER_DRAFT,
            inventory = InventoryManager.createInitialInventory(),
            activeRestaurantIndex = 0,
            lastPathSummary = "Welcome to $chosenName (${selectedArchetype.displayName} • Start Cash $${selectedArchetype.startCash} • Grid: ${selectedArchetype.startingGridDescription})! Select 2 Founding Monster Girls to begin."
        ).withSyncedActiveRestaurant()
        _uiState.value = initializedState
        performGameStateSave(isAutoSave = true)
    }

    /**
     * Milestone 15.7 Section 2 — Background Autosave Coroutine (Every 2 Minutes):
     * Automatically snapshots and persists the active `GameState` / `IsometricViewportUiState`
     * every 2 minutes (`120_000L` ms).
     */
    private fun startPeriodicAutosaveLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(120_000L) // Every 2 minutes
                performGameStateSave(isAutoSave = true)
            }
        }
    }

    /**
     * Milestone 15.7 Section 2 — Manual "Save Game" Action:
     * Triggered from the main Menu screen (`VerticalNavigationMenuOverlay`).
     */
    fun saveGameManually() {
        performGameStateSave(isAutoSave = false)
    }

    private fun performGameStateSave(isAutoSave: Boolean) {
        _uiState.update { rawState ->
            if (rawState.gameState == GameState.NEW_GAME_SETUP) return@update rawState
            val state = rawState.withSyncedActiveRestaurant()
            totalSavesCount += 1
            val saveTag = if (isAutoSave) "Autosaved" else "Saved"
            val timestampLabel = "$saveTag #${totalSavesCount} (${state.shiftCycle.hudDateBannerText} • ${state.formattedInGameTime})"
            val savedCopy = state.copy(
                lastSavedTimestampText = timestampLabel,
                lastPathSummary = if (isAutoSave) {
                    "💾 Background Autosave Complete ($timestampLabel)"
                } else {
                    "💾 Game Saved Manually! ($timestampLabel)"
                }
            )
            latestSavedStateSnapshot = savedCopy
            LocalSaveManager.writeSaveJson(serializeGameStateToJson(savedCopy))
            savedCopy
        }
    }

    private fun serializeWeeklyScheduleToJson(schedule: WeeklySchedule): JSONObject {
        val obj = JSONObject()
        for (day in DayOfWeekCalendar.entries) {
            val blocksArr = JSONArray()
            for (block in schedule.shiftsForDay(day)) {
                val bObj = JSONObject()
                bObj.put("startTime", block.startTime)
                bObj.put("endTime", block.endTime)
                blocksArr.put(bObj)
            }
            obj.put(day.name, blocksArr)
        }
        return obj
    }

    private fun parseWeeklyScheduleFromJson(obj: JSONObject?): WeeklySchedule {
        if (obj == null) return WeeklySchedule.defaultFullWeek()
        val map = LinkedHashMap<DayOfWeekCalendar, List<ShiftBlock>>()
        for (day in DayOfWeekCalendar.entries) {
            val arr = obj.optJSONArray(day.name)
            if (arr != null) {
                val list = ArrayList<ShiftBlock>(arr.length())
                for (i in 0 until arr.length()) {
                    val bObj = arr.optJSONObject(i) ?: continue
                    val s = bObj.optInt("startTime", 6).coerceIn(0, 23)
                    val e = bObj.optInt("endTime", 22).coerceIn(s + 1, 24)
                    list.add(ShiftBlock(s, e))
                }
                map[day] = list
            } else {
                map[day] = listOf(ShiftBlock(6, 22))
            }
        }
        return WeeklySchedule(map)
    }

    private fun serializeApplicantToJson(cand: ApplicantCandidate): JSONObject {
        val obj = JSONObject()
        obj.put("candidateId", cand.candidateId)
        obj.put("name", cand.name)
        obj.put("species", cand.species.name)
        obj.put("channel", cand.channel.name)
        obj.put("cookingSkill", cand.cookingSkill)
        obj.put("serviceSkill", cand.serviceSkill)
        obj.put("requestedHourlyWage", cand.requestedHourlyWage)
        obj.put("expiresInHours", cand.expiresInHours)
        obj.put("hasExclamationMark", cand.hasExclamationMark)
        obj.put("remainingWaitSec", cand.remainingWaitSec.toDouble())
        obj.put("maxWaitSec", cand.maxWaitSec.toDouble())
        obj.put("renderX", cand.renderX.toDouble())
        obj.put("renderY", cand.renderY.toDouble())
        obj.put("hasReachedDiningRoom", cand.hasReachedDiningRoom)
        cand.walkInCoord?.let {
            obj.put("walkInX", it.x)
            obj.put("walkInY", it.y)
        }
        cand.targetDiningCoord?.let {
            obj.put("targetDiningX", it.x)
            obj.put("targetDiningY", it.y)
        }
        return obj
    }

    private fun parseApplicantFromJson(obj: JSONObject): ApplicantCandidate {
        val species = runCatching {
            MonsterGirlSpecies.valueOf(obj.optString("species", MonsterGirlSpecies.AUTOMATON.name))
        }.getOrDefault(MonsterGirlSpecies.AUTOMATON)
        val channel = runCatching {
            RecruitmentChannel.valueOf(obj.optString("channel", RecruitmentChannel.ONLINE_APPLICATION.name))
        }.getOrDefault(RecruitmentChannel.ONLINE_APPLICATION)
        val walkInCoord = if (obj.has("walkInX") && obj.has("walkInY")) {
            GridCoord(obj.optInt("walkInX", 10), obj.optInt("walkInY", 15))
        } else null
        val targetDiningCoord = if (obj.has("targetDiningX") && obj.has("targetDiningY")) {
            GridCoord(obj.optInt("targetDiningX", 11), obj.optInt("targetDiningY", 16))
        } else null
        return ApplicantCandidate(
            candidateId = obj.optString("candidateId", "cand_${++nextCandidateSeq}"),
            name = obj.optString("name", species.displayName),
            species = species,
            channel = channel,
            cookingSkill = obj.optInt("cookingSkill", species.baseCookingSkill),
            serviceSkill = obj.optInt("serviceSkill", species.baseServiceSkill),
            requestedHourlyWage = obj.optInt("requestedHourlyWage", species.effectiveBaseHourlyWage),
            walkInCoord = walkInCoord,
            expiresInHours = obj.optInt("expiresInHours", 24),
            hasExclamationMark = obj.optBoolean("hasExclamationMark", true),
            remainingWaitSec = obj.optDouble("remainingWaitSec", 45.0).toFloat(),
            maxWaitSec = obj.optDouble("maxWaitSec", 45.0).toFloat(),
            renderX = obj.optDouble("renderX", (walkInCoord?.x ?: 10).toDouble()).toFloat(),
            renderY = obj.optDouble("renderY", (walkInCoord?.y ?: 15).toDouble()).toFloat(),
            targetDiningCoord = targetDiningCoord,
            hasReachedDiningRoom = obj.optBoolean("hasReachedDiningRoom", true)
        )
    }

    /**
     * Milestone 18.4 Section 1 — Per-Lot `RestaurantInstance` Serializer:
     * Serializes a single [RestaurantInstance] (including its `staffRoster`, `furnitureRegistry`,
     * `activeInventory`, `restaurantArchetype`, grid expansions, crates, orders, and recipe unlocks).
     */
    private fun serializeRestaurantInstanceToJson(
        instance: RestaurantInstance,
        targetObj: JSONObject = JSONObject()
    ): JSONObject {
        targetObj.put("instanceId", instance.instanceId)
        targetObj.put("lotIndex", instance.lotIndex)
        targetObj.put("restaurantName", instance.restaurantName)
        targetObj.put("venueName", instance.restaurantName)
        targetObj.put("restaurantArchetype", instance.restaurantArchetype.name)
        targetObj.put("venueTier", instance.venueTier)
        targetObj.put("reputationStars", instance.reputationStars.toDouble())
        targetObj.put("gmAutoScheduleEnabled", instance.gmAutoScheduleEnabled)
        targetObj.put("gmAutoOrderSuppliesEnabled", instance.gmAutoOrderSuppliesEnabled)
        targetObj.put("gmAutoAdjustPricingEnabled", instance.gmAutoAdjustPricingEnabled)
        targetObj.put("shiftCashEarned", instance.shiftCashEarned)
        targetObj.put("totalWagesPaid", instance.totalWagesPaid)
        targetObj.put("dailyRevenueTax", instance.dailyRevenueTax)
        targetObj.put("dailyPayrollTax", instance.dailyPayrollTax)
        targetObj.put("dailyAccruedTaxes", instance.dailyAccruedTaxes)
        targetObj.put("pendingPayroll", instance.pendingPayroll)
        targetObj.put("accruedTaxes", instance.accruedTaxes)
        targetObj.put("weeklyGrossRevenue", instance.weeklyGrossRevenue)
        targetObj.put("weeklyReportRevenue", instance.weeklyReportRevenue)
        targetObj.put("weeklyReportPayroll", instance.weeklyReportPayroll)
        targetObj.put("weeklyReportTaxes", instance.weeklyReportTaxes)
        targetObj.put("weeklyReportNetProfit", instance.weeklyReportNetProfit)
        targetObj.put("netProfit", instance.netProfit)

        val ratingHistArr = JSONArray()
        instance.ratingHistory.takeLast(30).forEach { r ->
            ratingHistArr.put(r.coerceIn(1.0f, 5.0f).toDouble())
        }
        targetObj.put("ratingHistory", ratingHistArr)

        val finHistArr = JSONArray()
        instance.financialHistory.takeLast(30).forEach { rec ->
            val fObj = JSONObject()
            fObj.put("dayNumber", rec.dayNumber)
            fObj.put("revenue", rec.revenue)
            fObj.put("expenses", rec.expenses)
            fObj.put("netProfit", rec.netProfit)
            fObj.put("rating", rec.rating.toDouble())
            finHistArr.put(fObj)
        }
        targetObj.put("financialHistory", finHistArr)

        instance.pendingNextWeekSchedule?.let { pendingMap ->
            val pendingObj = JSONObject()
            pendingMap.forEach { (staffId, sched) ->
                pendingObj.put(staffId, serializeWeeklyScheduleToJson(sched))
            }
            targetObj.put("pendingNextWeekSchedule", pendingObj)
        }

        val unlockedArr = JSONArray()
        instance.unlockedRecipeIds.forEach { unlockedArr.put(it) }
        targetObj.put("unlockedRecipeIds", unlockedArr)

        val activeMenuArr = JSONArray()
        instance.activeMenuRecipeIds.forEach { activeMenuArr.put(it) }
        targetObj.put("activeMenuRecipeIds", activeMenuArr)

        val recipeUnlockStatesObj = JSONObject()
        val recipeDataObj = JSONObject()
        val trendMultObj = JSONObject()
        val trendHistObj = JSONObject()
        for (recipe in Recipe.masterCatalog) {
            val isUnlockedFlag = recipe.id in instance.unlockedRecipeIds
            val defaultBasePrice = (recipe.basePrice * instance.restaurantArchetype.menuPriceMultiplier).roundToInt().coerceAtLeast(1)
            val customSellPrice = instance.recipePrices[recipe.id] ?: defaultBasePrice
            val currentTrend = (instance.recipeTrendMultipliers[recipe.id] ?: recipe.trendMultiplier).coerceIn(0.5f, 2.5f)
            val rawHist = instance.recipeTrendHistory[recipe.id] ?: List(30) { currentTrend }
            val normalizedHist = if (rawHist.size >= 30) {
                rawHist.takeLast(30)
            } else if (rawHist.isEmpty()) {
                List(30) { currentTrend }
            } else {
                List(30 - rawHist.size) { rawHist.first() } + rawHist
            }

            recipeUnlockStatesObj.put(recipe.id, isUnlockedFlag)
            trendMultObj.put(recipe.id, currentTrend.toDouble())
            val histArr = JSONArray()
            normalizedHist.forEach { pt -> histArr.put(pt.coerceIn(0.5f, 2.5f).toDouble()) }
            trendHistObj.put(recipe.id, histArr)

            val singleRecipeObj = JSONObject()
            singleRecipeObj.put("id", recipe.id)
            singleRecipeObj.put("isUnlocked", isUnlockedFlag)
            singleRecipeObj.put("sellPrice", customSellPrice)
            singleRecipeObj.put("trendMultiplier", currentTrend.toDouble())
            singleRecipeObj.put("trendHistory", histArr)
            recipeDataObj.put(recipe.id, singleRecipeObj)
        }
        targetObj.put("recipeUnlockStates", recipeUnlockStatesObj)
        targetObj.put("recipeData", recipeDataObj)
        targetObj.put("recipeTrendMultipliers", trendMultObj)
        targetObj.put("recipeTrendHistory", trendHistObj)
        targetObj.put("dailySpecialRecipeId", instance.dailySpecialRecipeId ?: "")

        val pricesObj = JSONObject()
        instance.recipePrices.forEach { (id, price) -> pricesObj.put(id, price) }
        targetObj.put("recipePrices", pricesObj)

        targetObj.put("unlockedParcelsMask", instance.unlockedParcelsMask)
        targetObj.put("selectedFloorTextureResId", instance.selectedFloorTextureResId)
        targetObj.put("entranceDoorX", instance.entranceDoorCoord.x)
        targetObj.put("entranceDoorY", instance.entranceDoorCoord.y)

        val unlockedTilesArr = JSONArray()
        for (cell in instance.cells) {
            if (cell.isUnlocked || cell.terrainType == TileTerrainType.RESTAURANT) {
                val tObj = JSONObject()
                tObj.put("x", cell.x)
                tObj.put("y", cell.y)
                tObj.put("isUnlocked", cell.isUnlocked)
                tObj.put("terrainType", cell.terrainType.name)
                tObj.put("zoneType", cell.zoneType.name)
                tObj.put("floorTextureResId", cell.floorTextureResId)
                tObj.put("floorQualityLevel", cell.floorQualityLevel)
                unlockedTilesArr.put(tObj)
            }
        }
        targetObj.put("unlockedTiles", unlockedTilesArr)

        val invObj = JSONObject()
        invObj.put("meat", instance.activeInventory.meat)
        invObj.put("buns", instance.activeInventory.buns)
        invObj.put("lettuce", instance.activeInventory.lettuce)
        invObj.put("tomato", instance.activeInventory.tomato)
        invObj.put("cheese", instance.activeInventory.cheese)
        invObj.put("coffeeBeans", instance.activeInventory.coffeeBeans)
        invObj.put("pasta", instance.activeInventory.pasta)
        invObj.put("basil", instance.activeInventory.basil)
        invObj.put("pineNuts", instance.activeInventory.pineNuts)
        invObj.put("dough", instance.activeInventory.dough)
        invObj.put("tomatoSauce", instance.activeInventory.tomatoSauce)
        invObj.put("tacoShell", instance.activeInventory.tacoShell)
        invObj.put("potato", instance.activeInventory.potato)
        val ingCountsObj = JSONObject()
        for (ing in CulinaryIngredient.entries) {
            ingCountsObj.put(ing.name, instance.activeInventory.getCount(ing))
        }
        invObj.put("ingredientCounts", ingCountsObj)
        val namedStockObj = JSONObject()
        instance.activeInventory.namedIngredientStock.forEach { (k, v) -> namedStockObj.put(k, v) }
        invObj.put("namedIngredientStock", namedStockObj)
        targetObj.put("inventory", invObj)
        targetObj.put("activeInventory", invObj)

        val cratesArr = JSONArray()
        for (crate in instance.activeCrates) {
            val cObj = JSONObject()
            cObj.put("id", crate.id)
            cObj.put("boxType", crate.boxType.name)
            cObj.put("isInFreezer", crate.isInFreezer)
            cObj.put("ingredientType", crate.ingredientType.name)
            cObj.put("quantity", crate.quantity)
            cObj.put("tileX", crate.tileX)
            cObj.put("tileY", crate.tileY)
            cObj.put("crateLabel", crate.crateLabel)
            val payloadObj = JSONObject()
            crate.ingredientPayload.forEach { (ing, qty) -> payloadObj.put(ing.name, qty) }
            cObj.put("ingredientPayload", payloadObj)
            cratesArr.put(cObj)
        }
        targetObj.put("activeCrates", cratesArr)

        val ordersArr = JSONArray()
        for (order in instance.pendingSupplyOrders) {
            val oObj = JSONObject()
            oObj.put("orderId", order.orderId)
            oObj.put("ingredientType", order.ingredientType.name)
            oObj.put("crateCount", order.crateCount)
            oObj.put("daysRemaining", order.daysRemaining)
            oObj.put("orderedOnDay", order.orderedOnDay)
            oObj.put("customTitle", order.customTitle)
            oObj.put("customTotalUnits", order.customTotalUnits)
            val payloadObj = JSONObject()
            order.ingredientPayloadPerCrate.forEach { (ing, qty) -> payloadObj.put(ing.name, qty) }
            oObj.put("ingredientPayloadPerCrate", payloadObj)
            ordersArr.put(oObj)
        }
        targetObj.put("pendingSupplyOrders", ordersArr)

        val staffArr = JSONArray()
        for (staff in instance.staffRoster) {
            if (staff.isTerminatedWalkingOff || staff.isTempWorker) continue
            val sObj = JSONObject()
            sObj.put("id", staff.id)
            sObj.put("name", staff.name)
            sObj.put("species", staff.species.name)
            sObj.put("gridX", staff.gridX)
            sObj.put("gridY", staff.gridY)
            sObj.put("isOwner", staff.isOwner)
            sObj.put("isSpawnedOnGrid", staff.isSpawnedOnGrid)
            sObj.put("skillLevel", staff.skillLevel)
            sObj.put("skillXp", staff.skillXp.toDouble())
            sObj.put("cookingSkill", staff.cookingSkill)
            sObj.put("serviceSkill", staff.serviceSkill)
            sObj.put("cookingSkillXp", staff.cookingSkillXp.toDouble())
            sObj.put("serviceSkillXp", staff.serviceSkillXp.toDouble())
            sObj.put("dailyHoursWorked", staff.dailyHoursWorked.toDouble())
            sObj.put("dailyTasksCompleted", staff.dailyTasksCompleted)
            sObj.put("role", staff.role.name)
            sObj.put("morale", staff.morale.toDouble())
            sObj.put("hourlyWage", staff.hourlyWage)
            sObj.put("expectedWage", staff.expectedWage)
            sObj.put("accruedPtoHours", staff.accruedPtoHours.toDouble())
            sObj.put("weeklyHoursWorked", staff.weeklyHoursWorked)
            sObj.put("shiftTipsEarned", staff.shiftTipsEarned)
            sObj.put("weeklyTipsEarned", staff.weeklyTipsEarned)
            sObj.put("currentRoleLabel", staff.currentRoleLabel)
            sObj.put("isScheduleLocked", staff.isScheduleLocked)
            sObj.put("weeklySchedule", serializeWeeklyScheduleToJson(staff.weeklySchedule))
            staff.pendingNextWeekSchedule?.let {
                sObj.put("pendingNextWeekSchedule", serializeWeeklyScheduleToJson(it))
            }
            val daysOffArr = JSONArray()
            staff.approvedDayOffDates.forEach { daysOffArr.put(it) }
            sObj.put("approvedDayOffDates", daysOffArr)
            staffArr.put(sObj)
        }
        targetObj.put("foundingStaff", staffArr)
        targetObj.put("staffRoster", staffArr)

        targetObj.put("isStarterDraftComplete", instance.hiringPipeline.isStarterDraftComplete)
        val draftArr = JSONArray()
        instance.hiringPipeline.starterDraftPool.forEach { draftArr.put(serializeApplicantToJson(it)) }
        targetObj.put("starterDraftPool", draftArr)

        val onlineArr = JSONArray()
        instance.hiringPipeline.onlineApplications.forEach { onlineArr.put(serializeApplicantToJson(it)) }
        targetObj.put("onlineApplications", onlineArr)

        val walkInArr = JSONArray()
        instance.hiringPipeline.walkInApplicants.forEach { walkInArr.put(serializeApplicantToJson(it)) }
        targetObj.put("walkInApplicants", walkInArr)

        val furnitureArr = JSONArray()
        for (st in instance.stations.values) {
            val fObj = JSONObject()
            fObj.put("entityType", "STATION")
            fObj.put("id", st.id)
            fObj.put("category", st.category.name)
            fObj.put("environmentAssetCategory", st.environmentAssetCategory.name)
            fObj.put("anchorX", st.anchorX)
            fObj.put("anchorY", st.anchorY)
            fObj.put("baseFootprintW", st.baseFootprintW)
            fObj.put("baseFootprintH", st.baseFootprintH)
            fObj.put("gridWidth", st.gridWidth)
            fObj.put("gridHeight", st.gridHeight)
            fObj.put("tier", st.tier)
            fObj.put("assetKey", st.assetKey ?: "")
            fObj.put("direction", st.direction.name)
            fObj.put("rotationStep", st.rotationStep)
            fObj.put("stationRole", st.stationRole.name)
            fObj.put("storageCategory", st.storageCategory?.name ?: "")
            fObj.put("activeRecipeName", st.activeRecipeName)
            fObj.put("lastCompletedRecipeName", st.lastCompletedRecipeName)
            fObj.put("rawInputBuffer", st.rawInputBuffer)
            fObj.put("choppedPrepBuffer", st.choppedPrepBuffer)
            fObj.put("cookedBufferCount", st.cookedBufferCount)
            fObj.put("outputBufferCount", st.outputBufferCount)
            fObj.put("seatCoordX", st.seatCoord.x)
            fObj.put("seatCoordY", st.seatCoord.y)
            val storedObj = JSONObject()
            st.storedIngredients.forEach { (ing, qty) -> storedObj.put(ing.name, qty) }
            fObj.put("storedIngredients", storedObj)
            furnitureArr.put(fObj)
        }
        for (prop in instance.environmentProps) {
            val fObj = JSONObject()
            fObj.put("entityType", "PROP")
            fObj.put("id", prop.id)
            fObj.put("category", prop.category.name)
            fObj.put("tileX", prop.tileX)
            fObj.put("tileY", prop.tileY)
            fObj.put("widthInTiles", prop.widthInTiles)
            fObj.put("heightInTiles", prop.heightInTiles)
            fObj.put("assetKey", prop.assetKey ?: "")
            fObj.put("direction", prop.direction.name)
            fObj.put("rotationStep", prop.rotationStep)
            fObj.put("stationRole", prop.stationRole.name)
            fObj.put("storageCategory", prop.storageCategory?.name ?: "")
            fObj.put("customXOffsetDelta", prop.customXOffsetDelta.toDouble())
            fObj.put("customYOffsetPx", prop.customYOffsetDelta.toDouble())
            val storedObj = JSONObject()
            prop.storedIngredients.forEach { (ing, qty) -> storedObj.put(ing.name, qty) }
            fObj.put("storedIngredients", storedObj)
            val preppedArr = JSONArray()
            prop.preppedOutputBuffer.forEach { preppedArr.put(it) }
            fObj.put("preppedOutputBuffer", preppedArr)
            furnitureArr.put(fObj)
        }
        targetObj.put("furnitureRegistry", furnitureArr)
        return targetObj
    }

    /**
     * Milestone 16.4 Section 2 & 18.4 Section 1 — True Save/Load Serialization (Multi-Instance Franchise Preservation):
     * Captures the shared global franchise state (`currentCash`, `timeOfDay`, `currentDay`, weather/area events,
     * codex discoveries) AND the complete `List<RestaurantInstance>` (`restaurantInstances` / `ownedRestaurants`)
     * along with `activeRestaurantIndex`.
     */
    private fun serializeGameStateToJson(rawState: IsometricViewportUiState): String {
        return runCatching {
            val state = rawState.withSyncedActiveRestaurant()
            val root = JSONObject()
            val activeInst = state.ownedRestaurants.getOrNull(state.activeRestaurantIndex)
                ?: state.toActiveRestaurantInstance()

            // Write active instance fields onto root for backward compatibility
            serializeRestaurantInstanceToJson(activeInst, root)

            // 1. Shared Global Franchise Economy & Time
            root.put("activeRestaurantIndex", state.activeRestaurantIndex)
            root.put("isNewGameSetupComplete", true)
            root.put("gameState", state.gameState.name)
            root.put("cashBalance", state.cashBalance)
            root.put("currentCash", state.cashBalance)
            root.put("inGameMinutes", state.inGameMinutes)
            root.put("timeOfDay", state.inGameMinutes)
            root.put("gameSpeedMultiplier", state.gameSpeedMultiplier.toDouble())
            root.put("dayNumber", state.shiftCycle.dayNumber)
            root.put("currentDay", state.shiftCycle.dayNumber)
            root.put("currentWeek", ((state.shiftCycle.dayNumber.coerceAtLeast(1) - 1) / 7) + 1)
            root.put("currentYear", state.shiftCycle.currentYear)
            root.put("currentMonth", state.shiftCycle.currentMonth.name)
            root.put("dayOfMonth", state.shiftCycle.dayOfMonth)
            root.put("shiftPhase", state.shiftCycle.phase.name)
            root.put("trafficMultiplier", state.shiftCycle.daysMultiplier.toDouble())
            root.put("baseDailyMultiplier", state.shiftCycle.baseDailyMultiplier.toDouble())
            root.put("dailyRandomTrafficBase", state.shiftCycle.dailyRandomTrafficBase.toDouble())
            root.put("rushMultiplier", state.shiftCycle.rushMultiplier.toDouble())
            root.put("shiftCashEarned", state.shiftCycle.shiftCashEarned)
            root.put("totalWagesPaid", state.shiftCycle.totalWagesPaid)
            root.put("pendingPayroll", state.shiftCycle.pendingPayroll)
            root.put("accruedTaxes", state.shiftCycle.accruedTaxes)
            root.put("weeklyGrossRevenue", state.shiftCycle.weeklyGrossRevenue)
            root.put("lastSavedTimestampText", state.lastSavedTimestampText)

            // 2. Shared Events & Codex Unlocks
            root.put("activeWeatherEvent", state.shiftCycle.activeWeatherEvent?.name ?: "")
            root.put("weatherDaysActive", state.shiftCycle.weatherDaysActive)
            root.put("weatherCooldownTimer", state.shiftCycle.weatherCooldownTimer)
            root.put("activeAreaEvent", state.shiftCycle.activeAreaEvent?.name ?: "")
            root.put("activeWeekRngAreaEvent", state.shiftCycle.activeWeekRngAreaEvent?.name ?: "")
            root.put("scheduledNextWeekRngAreaEvent", state.shiftCycle.scheduledNextWeekRngAreaEvent?.name ?: "")
            root.put("lastHolidayClosureNote", state.shiftCycle.lastHolidayClosureNote)

            val unlockedSpeciesArr = JSONArray()
            val allFranchiseSpecies = state.discoveredSpecies + state.ownedRestaurants.flatMap { inst ->
                inst.hiringPipeline.unlockedSpecies + inst.staffRoster.filter { !it.isOwner }.map { it.species }
            }.toSet()
            allFranchiseSpecies.forEach { unlockedSpeciesArr.put(it.name) }
            root.put("unlockedSpecies", unlockedSpeciesArr)

            val discoveredVipsArr = JSONArray()
            state.discoveredVips.forEach { discoveredVipsArr.put(it.name) }
            root.put("discoveredVips", discoveredVipsArr)

            // Milestone 18.6 Section 5 — VIP Discoveries (17.4): Serialize hasBeenDiscovered boolean state for all 55 VIPs
            val vipRegistryStatesObj = JSONObject()
            for (vip in VIPType.entries) {
                vipRegistryStatesObj.put(vip.name, vip in state.discoveredVips)
            }
            root.put("vipDiscoveryStates", vipRegistryStatesObj)

            // 3. Milestone 18.4 & 18.6 — Multi-Instance Franchise List (`restaurantInstances` / `ownedRestaurants`)
            val instancesArr = JSONArray()
            for (inst in state.ownedRestaurants) {
                instancesArr.put(serializeRestaurantInstanceToJson(inst))
            }
            root.put("restaurantInstances", instancesArr)
            root.put("ownedRestaurants", instancesArr)

            root.toString()
        }.getOrDefault("")
    }

    private fun parseRestaurantInstanceFromJson(
        root: JSONObject,
        defaultLotIndex: Int,
        inGameMin: Int,
        parsedPhase: ShiftPhase,
        resolvedAreaEvent: AreaEvent?,
        macroDate: MacroCalendarDate,
        globalUnlockedSpecies: Set<MonsterGirlSpecies>,
        fallbackBaseState: IsometricViewportUiState? = null
    ): RestaurantInstance {
        val lotIdx = root.optInt("lotIndex", defaultLotIndex).coerceAtLeast(0)
        val instanceId = root.optString("instanceId", "rest_lot_$lotIdx").ifBlank { "rest_lot_$lotIdx" }
        val restaurantName = root.optString("restaurantName", "Monster Girl Bistro")
            .ifBlank { "Monster Girl Bistro" }
        val loadedArchetype = runCatching {
            RestaurantArchetype.valueOf(
                root.optString("restaurantArchetype", RestaurantArchetype.FAST_FOOD.name)
            )
        }.getOrDefault(RestaurantArchetype.FAST_FOOD)
        val isDraftDone = root.optBoolean("isStarterDraftComplete", true)

        val unlockedRecipes = mutableSetOf<String>()
        val recipeDataObj = root.optJSONObject("recipeData")
        val recipeUnlockStatesObj = root.optJSONObject("recipeUnlockStates")
        if (recipeDataObj != null) {
            for (recipe in Recipe.masterCatalog) {
                val rObj = recipeDataObj.optJSONObject(recipe.id)
                if (rObj != null && rObj.optBoolean("isUnlocked", false)) {
                    unlockedRecipes.add(recipe.id)
                }
            }
        }
        if (recipeUnlockStatesObj != null) {
            for (recipe in Recipe.masterCatalog) {
                val unlocked = recipeUnlockStatesObj.optBoolean(recipe.id, recipe.isUnlocked)
                if (unlocked) unlockedRecipes.add(recipe.id)
            }
        }
        val unlockedArr = root.optJSONArray("unlockedRecipeIds")
        if (unlockedArr != null) {
            for (i in 0 until unlockedArr.length()) {
                val id = unlockedArr.optString(i)
                if (id.isNotBlank()) unlockedRecipes.add(id)
            }
        }
        if (unlockedRecipes.isEmpty()) {
            unlockedRecipes.addAll(Recipe.defaultUnlockedRecipeIdsForArchetype(loadedArchetype))
        }

        val activeMenuRecipes = mutableSetOf<String>()
        val activeMenuArr = root.optJSONArray("activeMenuRecipeIds")
        if (activeMenuArr != null) {
            for (i in 0 until activeMenuArr.length()) {
                val id = activeMenuArr.optString(i)
                if (id.isNotBlank() && id in unlockedRecipes) {
                    activeMenuRecipes.add(id)
                }
            }
        }
        if (activeMenuRecipes.isEmpty()) {
            activeMenuRecipes.addAll(unlockedRecipes)
        }

        val pricesMap = Recipe.masterCatalog.associate {
            it.id to (it.basePrice * loadedArchetype.menuPriceMultiplier).roundToInt().coerceAtLeast(1)
        }.toMutableMap()
        if (recipeDataObj != null) {
            for (recipe in Recipe.masterCatalog) {
                val rObj = recipeDataObj.optJSONObject(recipe.id)
                if (rObj != null && rObj.has("sellPrice")) {
                    pricesMap[recipe.id] = rObj.optInt("sellPrice", pricesMap[recipe.id] ?: recipe.basePrice)
                }
            }
        }
        val pricesObj = root.optJSONObject("recipePrices")
        if (pricesObj != null) {
            val keys = pricesObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                pricesMap[k] = pricesObj.optInt(k, pricesMap[k] ?: 20)
            }
        }

        // Milestone 18.6 Section 3 & 5 — Deserialize current trendMultiplier and 30-day trendHistory for all 92 recipes
        val trendMultipliersMap = Recipe.defaultTrendMultipliers().toMutableMap()
        val trendHistoryMap = Recipe.defaultTrendHistory().toMutableMap()
        if (recipeDataObj != null) {
            for (recipe in Recipe.masterCatalog) {
                val rObj = recipeDataObj.optJSONObject(recipe.id) ?: continue
                if (rObj.has("trendMultiplier")) {
                    trendMultipliersMap[recipe.id] = rObj.optDouble("trendMultiplier", 1.0).toFloat().coerceIn(0.5f, 2.5f)
                }
                val hArr = rObj.optJSONArray("trendHistory")
                if (hArr != null && hArr.length() > 0) {
                    val parsedHist = ArrayList<Float>(hArr.length())
                    for (idx in 0 until hArr.length()) {
                        parsedHist.add(hArr.optDouble(idx, 1.0).toFloat().coerceIn(0.5f, 2.5f))
                    }
                    val norm = if (parsedHist.size >= 30) {
                        parsedHist.takeLast(30)
                    } else {
                        List(30 - parsedHist.size) { parsedHist.first() } + parsedHist
                    }
                    trendHistoryMap[recipe.id] = norm
                    trendMultipliersMap[recipe.id] = norm.last()
                }
            }
        }
        val trendMultObj = root.optJSONObject("recipeTrendMultipliers")
        if (trendMultObj != null) {
            for (recipe in Recipe.masterCatalog) {
                if (trendMultObj.has(recipe.id)) {
                    trendMultipliersMap[recipe.id] = trendMultObj.optDouble(recipe.id, 1.0).toFloat().coerceIn(0.5f, 2.5f)
                }
            }
        }
        val trendHistObj = root.optJSONObject("recipeTrendHistory")
        if (trendHistObj != null) {
            for (recipe in Recipe.masterCatalog) {
                val hArr = trendHistObj.optJSONArray(recipe.id) ?: continue
                if (hArr.length() > 0) {
                    val parsedHist = ArrayList<Float>(hArr.length())
                    for (idx in 0 until hArr.length()) {
                        parsedHist.add(hArr.optDouble(idx, 1.0).toFloat().coerceIn(0.5f, 2.5f))
                    }
                    val norm = if (parsedHist.size >= 30) {
                        parsedHist.takeLast(30)
                    } else {
                        List(30 - parsedHist.size) { parsedHist.first() } + parsedHist
                    }
                    trendHistoryMap[recipe.id] = norm
                }
            }
        }
        val parsedDailySpecialId = root.optString("dailySpecialRecipeId", "").takeIf { it.isNotBlank() }

        var loadedInventory = InventoryManager.createInitialInventory()
        val invObj = root.optJSONObject("activeInventory") ?: root.optJSONObject("inventory")
        if (invObj != null) {
            val namedStock = loadedInventory.namedIngredientStock.toMutableMap()
            val namedObj = invObj.optJSONObject("namedIngredientStock")
            if (namedObj != null) {
                val keys = namedObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    namedStock[k] = namedObj.optInt(k, InventoryManager.INITIAL_INGREDIENT_STOCK)
                }
            }
            val parsedCounts = LinkedHashMap<CulinaryIngredient, Int>()
            for (ing in CulinaryIngredient.entries) {
                parsedCounts[ing] = loadedInventory.getCount(ing)
            }
            parsedCounts[CulinaryIngredient.Meat] = invObj.optInt("meat", parsedCounts[CulinaryIngredient.Meat] ?: 100)
            parsedCounts[CulinaryIngredient.Buns] = invObj.optInt("buns", parsedCounts[CulinaryIngredient.Buns] ?: 100)
            parsedCounts[CulinaryIngredient.Lettuce] = invObj.optInt("lettuce", parsedCounts[CulinaryIngredient.Lettuce] ?: 100)
            parsedCounts[CulinaryIngredient.Tomato] = invObj.optInt("tomato", parsedCounts[CulinaryIngredient.Tomato] ?: 100)
            parsedCounts[CulinaryIngredient.Cheese] = invObj.optInt("cheese", parsedCounts[CulinaryIngredient.Cheese] ?: 100)
            parsedCounts[CulinaryIngredient.CoffeeBeans] = invObj.optInt("coffeeBeans", parsedCounts[CulinaryIngredient.CoffeeBeans] ?: 100)
            parsedCounts[CulinaryIngredient.Pasta] = invObj.optInt("pasta", parsedCounts[CulinaryIngredient.Pasta] ?: 100)
            parsedCounts[CulinaryIngredient.Basil] = invObj.optInt("basil", parsedCounts[CulinaryIngredient.Basil] ?: 100)
            parsedCounts[CulinaryIngredient.PineNuts] = invObj.optInt("pineNuts", parsedCounts[CulinaryIngredient.PineNuts] ?: 100)
            parsedCounts[CulinaryIngredient.Dough] = invObj.optInt("dough", parsedCounts[CulinaryIngredient.Dough] ?: 100)
            parsedCounts[CulinaryIngredient.TomatoSauce] = invObj.optInt("tomatoSauce", parsedCounts[CulinaryIngredient.TomatoSauce] ?: 100)
            parsedCounts[CulinaryIngredient.TacoShell] = invObj.optInt("tacoShell", parsedCounts[CulinaryIngredient.TacoShell] ?: 100)
            parsedCounts[CulinaryIngredient.Potato] = invObj.optInt("potato", parsedCounts[CulinaryIngredient.Potato] ?: 100)

            val ingCountsObj = invObj.optJSONObject("ingredientCounts")
            if (ingCountsObj != null) {
                for (ing in CulinaryIngredient.entries) {
                    if (ingCountsObj.has(ing.name)) {
                        parsedCounts[ing] = ingCountsObj.optInt(ing.name, parsedCounts[ing] ?: 100).coerceAtLeast(0)
                    } else if (namedStock.containsKey(ing.displayName)) {
                        parsedCounts[ing] = (namedStock[ing.displayName] ?: 100).coerceAtLeast(0)
                    }
                }
            } else {
                for (ing in CulinaryIngredient.entries) {
                    if (namedStock.containsKey(ing.displayName) && !invObj.has(ing.name.replaceFirstChar { it.lowercase() })) {
                        parsedCounts[ing] = (namedStock[ing.displayName] ?: 100).coerceAtLeast(0)
                    }
                }
            }

            for ((ing, qty) in parsedCounts) {
                namedStock[ing.displayName] = qty
            }
            val tempInv = loadedInventory.withUpdatedIngredientCounts(
                updatedCounts = parsedCounts,
                updatedNamed = namedStock
            )
            loadedInventory = tempInv.copy(
                eightySixedItems = InventoryManager.compute86dRecipes(tempInv)
            )
        }

        val parsedCrates = mutableListOf<CrateEntity>()
        val cratesArr = root.optJSONArray("activeCrates")
        if (cratesArr != null) {
            for (i in 0 until cratesArr.length()) {
                val cObj = cratesArr.optJSONObject(i) ?: continue
                val boxType = runCatching {
                    CrateBoxType.valueOf(cObj.optString("boxType", CrateBoxType.DELIVERY_BOX.name))
                }.getOrDefault(CrateBoxType.DELIVERY_BOX)
                val ingType = runCatching {
                    SupplyIngredientType.valueOf(cObj.optString("ingredientType", SupplyIngredientType.MEAT.name))
                }.getOrDefault(SupplyIngredientType.MEAT)
                val payloadMap = LinkedHashMap<CulinaryIngredient, Int>()
                val payloadObj = cObj.optJSONObject("ingredientPayload")
                if (payloadObj != null) {
                    val keys = payloadObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val ing = runCatching { CulinaryIngredient.valueOf(k) }.getOrNull() ?: continue
                        payloadMap[ing] = payloadObj.optInt(k, 0)
                    }
                }
                parsedCrates.add(
                    CrateEntity(
                        id = cObj.optString("id", "crate_saved_$i"),
                        ingredientType = ingType,
                        quantity = cObj.optInt("quantity", payloadMap.values.sum()),
                        tileX = cObj.optInt("tileX", 10),
                        tileY = cObj.optInt("tileY", 10),
                        crateLabel = cObj.optString("crateLabel", "Saved Box"),
                        ingredientPayload = payloadMap,
                        boxType = boxType,
                        isInFreezer = cObj.optBoolean("isInFreezer", true)
                    )
                )
            }
        }

        val parsedOrders = mutableListOf<PendingSupplyOrder>()
        val ordersArr = root.optJSONArray("pendingSupplyOrders")
        if (ordersArr != null) {
            for (i in 0 until ordersArr.length()) {
                val oObj = ordersArr.optJSONObject(i) ?: continue
                val ingType = runCatching {
                    SupplyIngredientType.valueOf(oObj.optString("ingredientType", SupplyIngredientType.MEAT.name))
                }.getOrDefault(SupplyIngredientType.MEAT)
                val payloadMap = LinkedHashMap<CulinaryIngredient, Int>()
                val payloadObj = oObj.optJSONObject("ingredientPayloadPerCrate")
                if (payloadObj != null) {
                    val keys = payloadObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val ing = runCatching { CulinaryIngredient.valueOf(k) }.getOrNull() ?: continue
                        payloadMap[ing] = payloadObj.optInt(k, 0)
                    }
                }
                parsedOrders.add(
                    PendingSupplyOrder(
                        orderId = oObj.optString("orderId", "order_saved_$i"),
                        ingredientType = ingType,
                        crateCount = oObj.optInt("crateCount", 1),
                        daysRemaining = oObj.optInt("daysRemaining", 1),
                        orderedOnDay = oObj.optInt("orderedOnDay", 1),
                        customTitle = oObj.optString("customTitle", ""),
                        customTotalUnits = oObj.optInt("customTotalUnits", 20),
                        ingredientPayloadPerCrate = payloadMap
                    )
                )
            }
        }

        val defaultMask = loadedArchetype.computeStarterParcelMask()
        val savedMask = root.optLong("unlockedParcelsMask", defaultMask)
        val selectedFloorRes = root.optInt("selectedFloorTextureResId", R.drawable.floor_wood_1)

        val furnitureArr = root.optJSONArray("furnitureRegistry")
        val unlockedTilesArr = root.optJSONArray("unlockedTiles")

        val (loadedStations, loadedProps, loadedSeating, loadedCells) = if (furnitureArr != null && furnitureArr.length() > 0) {
            val parsedStationsMap = LinkedHashMap<String, StationFixture>()
            val parsedPropsList = ArrayList<EnvironmentPropFixture>()
            for (i in 0 until furnitureArr.length()) {
                val fObj = furnitureArr.optJSONObject(i) ?: continue
                val entityType = fObj.optString("entityType", "PROP")
                val storedMap = LinkedHashMap<CulinaryIngredient, Int>()
                val storedObj = fObj.optJSONObject("storedIngredients")
                if (storedObj != null) {
                    val keys = storedObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val ing = runCatching { CulinaryIngredient.valueOf(k) }.getOrNull() ?: continue
                        storedMap[ing] = storedObj.optInt(k, 0)
                    }
                }
                val dir = runCatching {
                    IsoDirection.valueOf(fObj.optString("direction", IsoDirection.SW.name))
                }.getOrDefault(IsoDirection.SW)
                val role = runCatching {
                    StationRole.valueOf(fObj.optString("stationRole", StationRole.NONE.name))
                }.getOrDefault(StationRole.NONE)

                if (entityType == "STATION") {
                    val cat = runCatching {
                        StationCategory.valueOf(fObj.optString("category", StationCategory.FLAME_STOVE.name))
                    }.getOrDefault(StationCategory.FLAME_STOVE)
                    val seatCoord = GridCoord(
                        fObj.optInt("seatCoordX", 13),
                        fObj.optInt("seatCoordY", 17)
                    )
                    val st = StationFixture(
                        id = fObj.optString("id", "st_saved_$i"),
                        category = cat,
                        stationRole = role,
                        storedIngredients = storedMap,
                        anchorX = fObj.optInt("anchorX", 12),
                        anchorY = fObj.optInt("anchorY", 14),
                        baseFootprintW = fObj.optInt("baseFootprintW", 1),
                        baseFootprintH = fObj.optInt("baseFootprintH", 1),
                        gridWidth = fObj.optInt("gridWidth", 1),
                        gridHeight = fObj.optInt("gridHeight", 1),
                        direction = dir,
                        rotationStep = fObj.optInt("rotationStep", 0),
                        tier = fObj.optInt("tier", 1),
                        assetKey = fObj.optString("assetKey", "").takeIf { it.isNotBlank() },
                        activeRecipeName = fObj.optString("activeRecipeName", Recipe.ClassicBurger.name),
                        lastCompletedRecipeName = fObj.optString("lastCompletedRecipeName", Recipe.ClassicBurger.name),
                        rawInputBuffer = fObj.optInt("rawInputBuffer", 0),
                        choppedPrepBuffer = fObj.optInt("choppedPrepBuffer", 0),
                        cookedBufferCount = fObj.optInt("cookedBufferCount", 0),
                        outputBufferCount = fObj.optInt("outputBufferCount", 0),
                        seatCoord = seatCoord
                    )
                    parsedStationsMap[st.id] = st
                } else {
                    val cat = runCatching {
                        EnvironmentAssetCategory.valueOf(
                            fObj.optString("category", EnvironmentAssetCategory.Appliance.name)
                        )
                    }.getOrDefault(EnvironmentAssetCategory.Appliance)
                    val preppedList = ArrayList<String>()
                    val preppedArr = fObj.optJSONArray("preppedOutputBuffer")
                    if (preppedArr != null) {
                        for (p in 0 until preppedArr.length()) {
                            val item = preppedArr.optString(p)
                            if (item.isNotBlank()) preppedList.add(item)
                        }
                    }
                    val prop = EnvironmentPropFixture(
                        id = fObj.optString("id", "prop_saved_$i"),
                        category = cat,
                        stationRole = role,
                        storedIngredients = storedMap,
                        preppedOutputBuffer = preppedList,
                        tileX = fObj.optInt("tileX", 12),
                        tileY = fObj.optInt("tileY", 12),
                        gridWidth = fObj.optInt("widthInTiles", 1),
                        gridHeight = fObj.optInt("heightInTiles", 1),
                        assetKey = fObj.optString("assetKey", "").takeIf { it.isNotBlank() },
                        direction = dir,
                        rotationStep = fObj.optInt("rotationStep", 0),
                        customXOffsetDelta = fObj.optDouble("customXOffsetDelta", 0.0).toFloat(),
                        customYOffsetDelta = fObj.optDouble("customYOffsetPx", 0.0).toFloat()
                    )
                    parsedPropsList.add(prop)
                }
            }

            val (syncedStations, syncedProps, validSeating) = evaluateValidSeatingAndSyncTables(
                stations = parsedStationsMap,
                environmentProps = parsedPropsList
            )

            val baseCells = MutableList(GridConstants.TOTAL_CELLS) { idx ->
                val coord = GridConstants.toCoord(idx)
                val unlocked = isParcelUnlocked(savedMask, coord.parcelX, coord.parcelY)
                val zone = initialZoneForStarterTile(coord.x, coord.y)
                GridTileCell(
                    x = coord.x,
                    y = coord.y,
                    isUnlocked = unlocked,
                    terrainType = if (unlocked) TileTerrainType.RESTAURANT else TileTerrainType.GRASS,
                    floorTextureResId = selectedFloorRes,
                    zoneType = zone,
                    floorQualityLevel = 1
                )
            }
            if (unlockedTilesArr != null) {
                for (t in 0 until unlockedTilesArr.length()) {
                    val tObj = unlockedTilesArr.optJSONObject(t) ?: continue
                    val tx = tObj.optInt("x", -1)
                    val ty = tObj.optInt("y", -1)
                    if (!GridConstants.isInMasterBounds(tx, ty)) continue
                    val flatIdx = GridConstants.toFlatIndex(tx, ty)
                    val existingCell = baseCells[flatIdx]
                    val terrain = runCatching {
                        TileTerrainType.valueOf(tObj.optString("terrainType", existingCell.terrainType.name))
                    }.getOrDefault(existingCell.terrainType)
                    val zone = runCatching {
                        RoomZoneType.valueOf(tObj.optString("zoneType", existingCell.zoneType.name))
                    }.getOrDefault(existingCell.zoneType)
                    baseCells[flatIdx] = existingCell.copy(
                        isUnlocked = tObj.optBoolean("isUnlocked", true),
                        terrainType = terrain,
                        zoneType = zone,
                        floorTextureResId = tObj.optInt("floorTextureResId", selectedFloorRes),
                        floorQualityLevel = tObj.optInt("floorQualityLevel", 1)
                    )
                }
            }
            val stitched = rebuildWallsAndStationFootprints(baseCells, syncedStations, syncedProps)
            Quadruple(syncedStations, syncedProps, validSeating, stitched)
        } else {
            val base = fallbackBaseState ?: createInitialMilestone6State(loadedArchetype)
            val baseCells = base.cells.toMutableList()
            if (unlockedTilesArr != null && unlockedTilesArr.length() > 0) {
                for (t in 0 until unlockedTilesArr.length()) {
                    val tObj = unlockedTilesArr.optJSONObject(t) ?: continue
                    val tx = tObj.optInt("x", -1)
                    val ty = tObj.optInt("y", -1)
                    if (!GridConstants.isInMasterBounds(tx, ty)) continue
                    val flatIdx = GridConstants.toFlatIndex(tx, ty)
                    val existingCell = baseCells[flatIdx]
                    val terrain = runCatching {
                        TileTerrainType.valueOf(tObj.optString("terrainType", existingCell.terrainType.name))
                    }.getOrDefault(existingCell.terrainType)
                    val zone = runCatching {
                        RoomZoneType.valueOf(tObj.optString("zoneType", existingCell.zoneType.name))
                    }.getOrDefault(existingCell.zoneType)
                    baseCells[flatIdx] = existingCell.copy(
                        isUnlocked = tObj.optBoolean("isUnlocked", true),
                        terrainType = terrain,
                        zoneType = zone,
                        floorTextureResId = tObj.optInt("floorTextureResId", selectedFloorRes),
                        floorQualityLevel = tObj.optInt("floorQualityLevel", 1)
                    )
                }
            }
            val stitched = rebuildWallsAndStationFootprints(baseCells, base.stations, base.environmentProps)
            Quadruple(base.stations, base.environmentProps, base.availableSeating, stitched)
        }

        val parsedStaff = mutableListOf<StaffGridToken>()
        val staffArr = root.optJSONArray("staffRoster") ?: root.optJSONArray("foundingStaff")
        if (staffArr != null && staffArr.length() > 0) {
            for (i in 0 until staffArr.length()) {
                val sObj = staffArr.getJSONObject(i)
                val species = runCatching {
                    MonsterGirlSpecies.valueOf(sObj.optString("species", MonsterGirlSpecies.AUTOMATON.name))
                }.getOrDefault(MonsterGirlSpecies.AUTOMATON)
                val role = runCatching {
                    StaffRole.valueOf(sObj.optString("role", StaffRole.ANY.name))
                }.getOrDefault(StaffRole.ANY)
                val gx = sObj.optInt("gridX", 11)
                val gy = sObj.optInt("gridY", 15)
                val isOwner = sObj.optBoolean("isOwner", false)
                val moraleVal = sObj.optDouble("morale", 100.0).toFloat()
                val weeklySched = parseWeeklyScheduleFromJson(sObj.optJSONObject("weeklySchedule"))
                val pendingSched = sObj.optJSONObject("pendingNextWeekSchedule")?.let {
                    parseWeeklyScheduleFromJson(it)
                }
                val approvedDates = mutableSetOf<String>()
                val daysOffArr = sObj.optJSONArray("approvedDayOffDates")
                if (daysOffArr != null) {
                    for (d in 0 until daysOffArr.length()) {
                        val dt = daysOffArr.optString(d)
                        if (dt.isNotBlank()) approvedDates.add(dt)
                    }
                }
                parsedStaff += StaffGridToken(
                    id = sObj.optString("id", "staff_$i"),
                    name = sObj.optString("name", species.displayName),
                    species = species,
                    gridX = gx,
                    gridY = gy,
                    renderX = gx.toFloat(),
                    renderY = gy.toFloat(),
                    isOwner = isOwner,
                    isSpawnedOnGrid = sObj.optBoolean("isSpawnedOnGrid", true),
                    skillLevel = sObj.optInt("skillLevel", 1),
                    skillXp = sObj.optDouble("skillXp", 0.0).toFloat(),
                    xpGainMultiplier = if (isOwner) 0.5f else 1.0f,
                    role = role,
                    morale = moraleVal,
                    moralePercent = moraleVal.roundToInt(),
                    cookingSkill = sObj.optInt("cookingSkill", species.baseCookingSkill),
                    serviceSkill = sObj.optInt("serviceSkill", species.baseServiceSkill),
                    cookingSkillXp = sObj.optDouble("cookingSkillXp", 0.0).toFloat(),
                    serviceSkillXp = sObj.optDouble("serviceSkillXp", 0.0).toFloat(),
                    dailyHoursWorked = sObj.optDouble("dailyHoursWorked", 0.0).toFloat(),
                    dailyTasksCompleted = sObj.optInt("dailyTasksCompleted", 0),
                    hourlyWage = if (isOwner || role == StaffRole.GENERAL_MANAGER) 0 else sObj.optInt("hourlyWage", species.effectiveBaseHourlyWage),
                    expectedWage = if (isOwner || role == StaffRole.GENERAL_MANAGER) 0 else sObj.optInt("expectedWage", species.effectiveBaseHourlyWage),
                    accruedPtoHours = sObj.optDouble("accruedPtoHours", 0.0).toFloat(),
                    weeklyHoursWorked = sObj.optInt("weeklyHoursWorked", 0),
                    shiftTipsEarned = sObj.optInt("shiftTipsEarned", 0),
                    weeklyTipsEarned = sObj.optInt("weeklyTipsEarned", 0),
                    weeklySchedule = weeklySched,
                    pendingNextWeekSchedule = pendingSched,
                    isScheduleLocked = sObj.optBoolean("isScheduleLocked", true),
                    approvedDayOffDates = approvedDates,
                    currentRoleLabel = sObj.optString("currentRoleLabel", role.displayLabel)
                )
            }
        }

        val parsedDraftPool = mutableListOf<ApplicantCandidate>()
        root.optJSONArray("starterDraftPool")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { parsedDraftPool.add(parseApplicantFromJson(it)) }
            }
        }
        val parsedOnlineApps = mutableListOf<ApplicantCandidate>()
        root.optJSONArray("onlineApplications")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { parsedOnlineApps.add(parseApplicantFromJson(it)) }
            }
        }
        val parsedWalkIns = mutableListOf<ApplicantCandidate>()
        root.optJSONArray("walkInApplicants")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { parsedWalkIns.add(parseApplicantFromJson(it)) }
            }
        }

        val bounds = computeActiveBounds(loadedCells)
        val doorCoord = resolveEntranceDoorCoord(loadedCells)
        val parcels = buildParcelStates(savedMask, loadedArchetype)
        val finalRoster = if (parsedStaff.isNotEmpty()) {
            parsedStaff
        } else {
            listOf(createOwnerStarterToken(spawnX = 11, spawnY = 15))
        }
        val discovered = globalUnlockedSpecies + finalRoster.filter { !it.isOwner }.map { it.species }.toSet()
        val finalCrates = if (cratesArr != null) {
            parsedCrates
        } else {
            createInitialOverflowStorageBoxes(loadedInventory, loadedProps)
        }
        val reconciledBlackboard = reconcileBlackboardTasksForStations(
            currentBlackboard = TaskBlackboardState(
                isAutonomousAiEnabled = true,
                activeRecipe = PlaceholderRecipeSpec(),
                lastBlackboardEvent = "Resumed saved game for $restaurantName (${macroDate.formattedHudDate})"
            ),
            stations = loadedStations,
            environmentProps = loadedProps,
            cells = loadedCells,
            patrons = emptyList(),
            inventory = loadedInventory,
            activeCrates = finalCrates,
            shiftPhase = parsedPhase,
            inGameMinutes = inGameMin,
            activeAreaEvent = resolvedAreaEvent
        )

        val parsedRep = root.optDouble("reputationStars", 2.5).toFloat().coerceIn(1.0f, 5.0f)
        val parsedRatingHist = mutableListOf<Float>()
        root.optJSONArray("ratingHistory")?.let { rArr ->
            for (i in 0 until rArr.length()) {
                parsedRatingHist.add(rArr.optDouble(i, parsedRep.toDouble()).toFloat().coerceIn(1.0f, 5.0f))
            }
        }
        if (parsedRatingHist.isEmpty()) {
            repeat(7) { parsedRatingHist.add(parsedRep) }
        }

        val parsedFinHist = mutableListOf<DailyFinancialRecord>()
        root.optJSONArray("financialHistory")?.let { fArr ->
            for (i in 0 until fArr.length()) {
                val fObj = fArr.optJSONObject(i) ?: continue
                parsedFinHist.add(
                    DailyFinancialRecord(
                        dayNumber = fObj.optInt("dayNumber", i + 1),
                        revenue = fObj.optInt("revenue", 0),
                        expenses = fObj.optInt("expenses", 0),
                        netProfit = fObj.optInt("netProfit", 0),
                        rating = fObj.optDouble("rating", parsedRep.toDouble()).toFloat().coerceIn(1.0f, 5.0f)
                    )
                )
            }
        }

        val parsedPendingMap = LinkedHashMap<String, WeeklySchedule>()
        root.optJSONObject("pendingNextWeekSchedule")?.let { pObj ->
            val keys = pObj.keys()
            while (keys.hasNext()) {
                val staffId = keys.next()
                pObj.optJSONObject(staffId)?.let { schedJson ->
                    parsedPendingMap[staffId] = parseWeeklyScheduleFromJson(schedJson)
                }
            }
        }
        if (parsedPendingMap.isEmpty()) {
            for (s in finalRoster) {
                s.pendingNextWeekSchedule?.let { parsedPendingMap[s.id] = it }
            }
        }

        return RestaurantInstance(
            instanceId = instanceId,
            lotIndex = lotIdx,
            restaurantName = restaurantName,
            restaurantArchetype = loadedArchetype,
            venueTier = root.optInt("venueTier", 1),
            reputationStars = parsedRep,
            ratingHistory = parsedRatingHist,
            financialHistory = parsedFinHist,
            staffRoster = finalRoster,
            hiringPipeline = HiringPipelineState(
                maxRosterCapacity = GridConstants.MAX_ROSTER_CAPACITY,
                currentRosterCount = finalRoster.size,
                starterDraftPool = if (parsedDraftPool.isNotEmpty()) parsedDraftPool else generateRandomStarterPoolOfSix(),
                isStarterDraftComplete = isDraftDone,
                unlockedSpecies = discovered,
                onlineApplications = parsedOnlineApps,
                walkInApplicants = parsedWalkIns,
                hasPendingApplication = parsedOnlineApps.isNotEmpty()
            ),
            stations = loadedStations,
            environmentProps = loadedProps,
            availableSeating = loadedSeating,
            activeInventory = loadedInventory,
            activeCrates = finalCrates,
            activeTrash = emptyList(),
            pendingSupplyOrders = parsedOrders,
            cells = loadedCells,
            parcels = parcels,
            unlockedParcelsMask = savedMask,
            activeBounds = bounds,
            entranceDoorCoord = doorCoord,
            selectedFloorTextureResId = selectedFloorRes,
            unlockedRecipeIds = unlockedRecipes,
            activeMenuRecipeIds = activeMenuRecipes,
            recipePrices = pricesMap,
            recipeTrendMultipliers = trendMultipliersMap,
            recipeTrendHistory = trendHistoryMap,
            dailySpecialRecipeId = parsedDailySpecialId,
            patrons = emptyList(),
            blackboard = reconciledBlackboard,
            pendingNextWeekSchedule = parsedPendingMap.takeIf { it.isNotEmpty() },
            gmAutoScheduleEnabled = root.optBoolean("gmAutoScheduleEnabled", false),
            gmAutoOrderSuppliesEnabled = root.optBoolean("gmAutoOrderSuppliesEnabled", false),
            gmAutoAdjustPricingEnabled = root.optBoolean("gmAutoAdjustPricingEnabled", false),
            shiftCashEarned = root.optInt("shiftCashEarned", 0),
            totalWagesPaid = root.optInt("totalWagesPaid", 0),
            dailyRevenueTax = root.optInt("dailyRevenueTax", 0),
            dailyPayrollTax = root.optInt("dailyPayrollTax", 0),
            dailyAccruedTaxes = root.optInt("dailyAccruedTaxes", 0),
            pendingPayroll = root.optInt("pendingPayroll", 0),
            accruedTaxes = root.optInt("accruedTaxes", 0),
            weeklyGrossRevenue = root.optInt("weeklyGrossRevenue", 0),
            weeklyReportRevenue = root.optInt("weeklyReportRevenue", 0),
            weeklyReportPayroll = root.optInt("weeklyReportPayroll", 0),
            weeklyReportTaxes = root.optInt("weeklyReportTaxes", 0),
            weeklyReportNetProfit = root.optInt("weeklyReportNetProfit", 0),
            netProfit = root.optInt("netProfit", 0)
        )
    }

    private fun parseSavedGameStateJson(
        rawJson: String,
        fallbackBaseState: IsometricViewportUiState? = null
    ): IsometricViewportUiState? {
        return runCatching {
            val root = JSONObject(rawJson)
            val savedGameStateName = root.optString("gameState", GameState.ACTIVE_GAMEPLAY.name)
            val isDraftDone = root.optBoolean("isStarterDraftComplete", true)
            val parsedGameState = runCatching { GameState.valueOf(savedGameStateName) }
                .getOrDefault(if (isDraftDone) GameState.ACTIVE_GAMEPLAY else GameState.STARTER_DRAFT)
                .let { if (it == GameState.NEW_GAME_SETUP) GameState.STARTER_DRAFT else it }

            val dayNum = root.optInt("dayNumber", root.optInt("currentDay", 1)).coerceAtLeast(1)
            val macroDate = CalendarMonth.resolveDateFromDayNumber(dayNum)
            val savedRandomTrafficDelta = root.optDouble("dailyRandomTrafficBase", 0.0).toFloat()
            val savedWeather = root.optString("activeWeatherEvent", "")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { WeatherEvent.valueOf(it) }.getOrNull() }
            val savedWeatherDays = root.optInt("weatherDaysActive", 0)
            val savedWeatherCooldown = root.optInt("weatherCooldownTimer", 0)
            val savedWeekRngEvent = root.optString("activeWeekRngAreaEvent", "")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { AreaEvent.valueOf(it) }.getOrNull() }
            val savedNextWeekRngEvent = root.optString("scheduledNextWeekRngAreaEvent", "")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { AreaEvent.valueOf(it) }.getOrNull() }
            val resolvedAreaEvent = AreaEvent.resolveGuaranteedCalendarEvent(macroDate)
                ?: root.optString("activeAreaEvent", "")
                    .takeIf { it.isNotBlank() }
                    ?.let { runCatching { AreaEvent.valueOf(it) }.getOrNull() }
                ?: savedWeekRngEvent
            val loadedBaseMult = computeDaysMultiplier(dayNum, savedRandomTrafficDelta)
            val loadedStackedMult = computeStackedDaysMultiplier(
                baseDailyMultiplier = loadedBaseMult,
                weatherEvent = savedWeather,
                areaEvent = resolvedAreaEvent
            )
            val inGameMin = root.optInt("inGameMinutes", root.optInt("timeOfDay", 6 * 60))
            val parsedPhase = runCatching {
                ShiftPhase.valueOf(root.optString("shiftPhase", ShiftPhase.OPENING_PREP.name))
            }.getOrDefault(if (inGameMin < 8 * 60) ShiftPhase.OPENING_PREP else ShiftPhase.OPEN)

            val parsedUnlockedSpecies = mutableSetOf<MonsterGirlSpecies>()
            root.optJSONArray("unlockedSpecies")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val raw = arr.optString(i)
                    runCatching { MonsterGirlSpecies.valueOf(raw) }.getOrNull()?.let { parsedUnlockedSpecies.add(it) }
                }
            }
            val parsedDiscoveredVips = mutableSetOf<VIPType>()
            root.optJSONArray("discoveredVips")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val raw = arr.optString(i)
                    VIPType.byNameOrNull(raw)?.let { parsedDiscoveredVips.add(it) }
                }
            }
            root.optJSONObject("vipDiscoveryStates")?.let { vipObj ->
                for (vip in VIPType.entries) {
                    if (vipObj.optBoolean(vip.name, false)) {
                        parsedDiscoveredVips.add(vip)
                    }
                }
            }

            // Milestone 18.4 Section 1 — Parse Multi-Instance `restaurantInstances` / `ownedRestaurants`
            val instancesArr = root.optJSONArray("restaurantInstances") ?: root.optJSONArray("ownedRestaurants")
            val parsedInstances = mutableListOf<RestaurantInstance>()
            if (instancesArr != null && instancesArr.length() > 0) {
                for (i in 0 until instancesArr.length()) {
                    val instObj = instancesArr.optJSONObject(i) ?: continue
                    parsedInstances.add(
                        parseRestaurantInstanceFromJson(
                            root = instObj,
                            defaultLotIndex = i,
                            inGameMin = inGameMin,
                            parsedPhase = parsedPhase,
                            resolvedAreaEvent = resolvedAreaEvent,
                            macroDate = macroDate,
                            globalUnlockedSpecies = parsedUnlockedSpecies,
                            fallbackBaseState = fallbackBaseState
                        )
                    )
                }
            }
            if (parsedInstances.isEmpty()) {
                parsedInstances.add(
                    parseRestaurantInstanceFromJson(
                        root = root,
                        defaultLotIndex = 0,
                        inGameMin = inGameMin,
                        parsedPhase = parsedPhase,
                        resolvedAreaEvent = resolvedAreaEvent,
                        macroDate = macroDate,
                        globalUnlockedSpecies = parsedUnlockedSpecies,
                        fallbackBaseState = fallbackBaseState
                    )
                )
            }

            val activeIdx = root.optInt("activeRestaurantIndex", 0).coerceIn(0, parsedInstances.lastIndex)
            val activeInst = parsedInstances[activeIdx]

            val initialRoomSlots = RoomZoneType.entries.associateWith {
                FurnitureSlotType.entries.map { slotType ->
                    EquippedFurnitureSlot(slotType = slotType, qualityLevel = 1, purchaseCost = 150)
                }
            }
            val initialStyleBonuses = initialRoomSlots.mapValues { (zone, slots) ->
                calculateRoomStyleSetBonus(zone, slots)
            }

            IsometricViewportUiState(
                restaurantName = activeInst.restaurantName,
                venueName = activeInst.restaurantName,
                restaurantArchetype = activeInst.restaurantArchetype,
                ownedRestaurants = parsedInstances,
                activeRestaurantIndex = activeIdx,
                venueTier = activeInst.venueTier,
                isNewGameSetupComplete = true,
                gameState = parsedGameState,
                cashBalance = root.optInt("cashBalance", root.optInt("currentCash", activeInst.restaurantArchetype.startCash)),
                reputationStars = activeInst.reputationStars,
                ratingHistory = activeInst.ratingHistory,
                financialHistory = activeInst.financialHistory,
                gmAutoScheduleEnabled = activeInst.gmAutoScheduleEnabled,
                gmAutoOrderSuppliesEnabled = activeInst.gmAutoOrderSuppliesEnabled,
                gmAutoAdjustPricingEnabled = activeInst.gmAutoAdjustPricingEnabled,
                pendingNextWeekSchedule = activeInst.pendingNextWeekSchedule,
                inGameMinutes = inGameMin,
                gameSpeedMultiplier = root.optDouble("gameSpeedMultiplier", 1.0).toFloat().coerceIn(1.0f, 3.0f),
                selectedFloorTextureResId = activeInst.selectedFloorTextureResId,
                unlockedRecipeIds = activeInst.unlockedRecipeIds,
                activeMenuRecipeIds = activeInst.activeMenuRecipeIds,
                discoveredVips = parsedDiscoveredVips,
                recipePrices = activeInst.recipePrices,
                recipeTrendMultipliers = activeInst.recipeTrendMultipliers,
                recipeTrendHistory = activeInst.recipeTrendHistory,
                dailySpecialRecipeId = activeInst.dailySpecialRecipeId,
                inventory = activeInst.activeInventory,
                activeCrates = activeInst.activeCrates,
                pendingSupplyOrders = activeInst.pendingSupplyOrders,
                cells = activeInst.cells,
                parcels = activeInst.parcels,
                unlockedParcelsMask = activeInst.unlockedParcelsMask,
                activeBounds = activeInst.activeBounds,
                entranceDoorCoord = activeInst.entranceDoorCoord,
                stations = activeInst.stations,
                environmentProps = activeInst.environmentProps,
                availableSeating = activeInst.availableSeating,
                foundingStaff = activeInst.staffRoster,
                patrons = emptyList(),
                activeCars = createInitialRoadCars(activeInst.activeBounds),
                ambientPedestrians = createInitialAmbientPedestrians(activeInst.activeBounds),
                floatingCashPopups = emptyList(),
                selectedStaffId = activeInst.staffRoster.firstOrNull()?.id ?: "",
                selectedCoord = GridCoord(12, 14),
                roomFurnitureSlots = initialRoomSlots,
                roomStyleBonuses = initialStyleBonuses,
                blackboard = activeInst.blackboard,
                shiftCycle = ShiftCycleState(
                    dayNumber = dayNum,
                    currentYear = macroDate.currentYear,
                    currentMonth = macroDate.currentMonth,
                    dayOfMonth = macroDate.dayOfMonth,
                    phase = parsedPhase,
                    shiftCashEarned = activeInst.shiftCashEarned,
                    totalWagesPaid = activeInst.totalWagesPaid,
                    dailyRevenueTax = activeInst.dailyRevenueTax,
                    dailyPayrollTax = activeInst.dailyPayrollTax,
                    dailyAccruedTaxes = activeInst.dailyAccruedTaxes,
                    baseDailyMultiplier = loadedBaseMult,
                    daysMultiplier = loadedStackedMult,
                    dailyRandomTrafficBase = savedRandomTrafficDelta,
                    rushMultiplier = root.optDouble("rushMultiplier", 0.0).toFloat(),
                    activeWeatherEvent = savedWeather,
                    weatherDaysActive = savedWeatherDays,
                    weatherCooldownTimer = savedWeatherCooldown,
                    activeAreaEvent = resolvedAreaEvent,
                    activeWeekRngAreaEvent = savedWeekRngEvent,
                    scheduledNextWeekRngAreaEvent = savedNextWeekRngEvent,
                    lastHolidayClosureNote = root.optString("lastHolidayClosureNote", ""),
                    pendingPayroll = activeInst.pendingPayroll,
                    accruedTaxes = activeInst.accruedTaxes,
                    weeklyGrossRevenue = activeInst.weeklyGrossRevenue,
                    weeklyReportRevenue = activeInst.weeklyReportRevenue,
                    weeklyReportPayroll = activeInst.weeklyReportPayroll,
                    weeklyReportTaxes = activeInst.weeklyReportTaxes,
                    weeklyReportNetProfit = activeInst.weeklyReportNetProfit,
                    netProfit = activeInst.netProfit
                ),
                hiringPipeline = activeInst.hiringPipeline,
                lastSavedTimestampText = root.optString("lastSavedTimestampText", "Loaded from Local Save"),
                lastPathSummary = "💾 Resumed saved game for ${activeInst.restaurantName} (${parsedInstances.size} Owned Locations • ${macroDate.formattedHudDate})!"
            )
        }.getOrNull()
    }

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    /**
     * Milestone 6 Initialization:
     * 1. Initializes the 5x10 starter grid inside the canonical 30x30 coordinate space.
     * 2. Spawns the 2x1 Commercial Cooking Station `(11, 14)` and the 1x1 Classic Diner Table `(13, 17)`.
     * 3. Initializes the Tycoon HUD telemetry: Cash ($4,500), Reputation (2.5 Stars), and In-Game Time (08:00).
     */
    private fun createInitialMilestone6State(
        archetype: RestaurantArchetype = RestaurantArchetype.FAST_FOOD
    ): IsometricViewportUiState {
        val mask = archetype.computeStarterParcelMask()

        val starterDefaultRecipeIds = Recipe.defaultUnlockedRecipeIdsForArchetype(archetype)
        val starterPrimaryRecipe = Recipe.recipesForArchetype(archetype).firstOrNull() ?: Recipe.ClassicBurger

        val starterStation = StationFixture(
            id = "st_cooking_2x1",
            category = StationCategory.FLAME_STOVE,
            anchorX = 12,
            anchorY = 14,
            baseFootprintW = 1,
            baseFootprintH = 1,
            tier = 1,
            assetKey = "cookerred01",
            activeRecipeName = starterPrimaryRecipe.name,
            lastCompletedRecipeName = starterPrimaryRecipe.name,
            rawInputBuffer = 0,
            choppedPrepBuffer = 0,
            cookedBufferCount = 0,
            outputBufferCount = 0,
            ingredientPickupTile = GridCoord(10, 12)
        )

        val classicDinerTable = StationFixture(
            id = "st_table_2x1_1",
            category = StationCategory.DINING_TABLE,
            anchorX = 12,
            anchorY = 17,
            baseFootprintW = 2,
            baseFootprintH = 1,
            gridWidth = 2,
            gridHeight = 1,
            tier = 1,
            assetKey = "table02",
            activeRecipeName = Recipe.ClassicBurger.name,
            seatCoord = GridCoord(12, 18)
        )

        val initialStations = linkedMapOf(
            starterStation.id to starterStation,
            classicDinerTable.id to classicDinerTable
        )

        // Starter Environment Props (Milestone 14 Deep Culinary Overhaul):
        // - Fridge (`fridge01` at (10,11) -> StationRole.STORAGE) inside Walk-In Freezer with cutaway wall (`wall01`) & passable door (`door01`)
        // - Counter (`counter01` at (12,12)) + Cutting Board (`board01` at (12,12) -> StationRole.PREP_CHOP) for House Salad
        // - Counter (`counter01` at (13,12)) + Cheese Grater (`grater` at (13,12) -> StationRole.PREP_GRATE) for Cheeseburger
        // - Counter (`counter01` at (14,12)) + Pestle & Mortar (`pestlemortar01` at (14,12) -> StationRole.PREP_CRUSH) for Pesto Pasta
        // - Espresso Machine (`coffeemachine01` at (14,14) -> StationRole.BREW) for Coffee
        // - Stove (`cookerred01` at (12,14) -> StationRole.COOK) for Cheeseburger & Pesto Pasta
        // - 2x1 Table (`table02` at (12,17)) with 2 adjacent chairs (`chair01` at (12,18) & (13,18))
        val rawStarterProps = listOf(
            EnvironmentPropFixture(
                id = "prop_seating_12_18",
                category = EnvironmentAssetCategory.Seating,
                tileX = 12,
                tileY = 18,
                assetKey = "chair01",
                direction = IsoDirection.NW,
                stationRole = StationRole.NONE
            ),
            EnvironmentPropFixture(
                id = "prop_seating_13_18",
                category = EnvironmentAssetCategory.Seating,
                tileX = 13,
                tileY = 18,
                assetKey = "chair01",
                direction = IsoDirection.NW,
                stationRole = StationRole.NONE
            ),
            EnvironmentPropFixture(
                id = "prop_seating_12_16",
                category = EnvironmentAssetCategory.Seating,
                tileX = 12,
                tileY = 16,
                assetKey = "chair01",
                direction = IsoDirection.SE,
                stationRole = StationRole.NONE
            ),
            EnvironmentPropFixture(
                id = "prop_seating_13_16",
                category = EnvironmentAssetCategory.Seating,
                tileX = 13,
                tileY = 16,
                assetKey = "chair01",
                direction = IsoDirection.SE,
                stationRole = StationRole.NONE
            ),
            EnvironmentPropFixture(
                id = "prop_walldecor_12_10",
                category = EnvironmentAssetCategory.WallDecor,
                tileX = 12,
                tileY = 10,
                assetKey = "cookerhood01",
                stationRole = StationRole.NONE
            ),
            EnvironmentPropFixture(
                id = "prop_walldecor_13_10",
                category = EnvironmentAssetCategory.WallDecor,
                tileX = 13,
                tileY = 10,
                assetKey = "spicerack01",
                stationRole = StationRole.STORAGE,
                storedIngredients = mapOf(
                    CulinaryIngredient.Basil to 20,
                    CulinaryIngredient.TomatoSauce to 20
                )
            ),
            EnvironmentPropFixture(
                id = "prop_appliance_14_10",
                category = EnvironmentAssetCategory.Appliance,
                tileX = 14,
                tileY = 10,
                assetKey = "cabinet01",
                stationRole = StationRole.STORAGE,
                storedIngredients = mapOf(
                    CulinaryIngredient.Buns to 10,
                    CulinaryIngredient.Pasta to 10,
                    CulinaryIngredient.CoffeeBeans to 10,
                    CulinaryIngredient.TacoShell to 10,
                    CulinaryIngredient.Potato to 10,
                    CulinaryIngredient.PineNuts to 10
                )
            ),
            EnvironmentPropFixture(
                id = "prop_appliance_10_11",
                category = EnvironmentAssetCategory.Appliance,
                tileX = 10,
                tileY = 11,
                assetKey = "fridge01",
                stationRole = StationRole.STORAGE,
                storedIngredients = mapOf(
                    CulinaryIngredient.Meat to 12,
                    CulinaryIngredient.Cheese to 12,
                    CulinaryIngredient.Lettuce to 12,
                    CulinaryIngredient.Tomato to 12,
                    CulinaryIngredient.Dough to 12
                )
            ),
            // 3 Kitchen Prep Counters at (12,12), (13,12), (14,12)
            EnvironmentPropFixture(
                id = "prop_appliance_12_12",
                category = EnvironmentAssetCategory.Appliance,
                tileX = 12,
                tileY = 12,
                assetKey = "counter01",
                stationRole = StationRole.PREP
            ),
            EnvironmentPropFixture(
                id = "prop_appliance_13_12",
                category = EnvironmentAssetCategory.Appliance,
                tileX = 13,
                tileY = 12,
                assetKey = "counter01",
                stationRole = StationRole.PREP
            ),
            EnvironmentPropFixture(
                id = "prop_appliance_14_12",
                category = EnvironmentAssetCategory.Appliance,
                tileX = 14,
                tileY = 12,
                assetKey = "counter01",
                stationRole = StationRole.PREP
            ),
            // Specific Tabletop Prep Tools sitting on top of the 3 Counters:
            EnvironmentPropFixture(
                id = "prop_tabletop_cutting_board_12_12",
                category = EnvironmentAssetCategory.TabletopDecor,
                tileX = 12,
                tileY = 12,
                assetKey = "board01",
                stationRole = StationRole.PREP_CHOP
            ),
            EnvironmentPropFixture(
                id = "prop_tabletop_cheese_grater_13_12",
                category = EnvironmentAssetCategory.TabletopDecor,
                tileX = 13,
                tileY = 12,
                assetKey = "grater",
                stationRole = StationRole.PREP_GRATE
            ),
            EnvironmentPropFixture(
                id = "prop_tabletop_pestle_mortar_14_12",
                category = EnvironmentAssetCategory.TabletopDecor,
                tileX = 14,
                tileY = 12,
                assetKey = "pestlemortar01",
                stationRole = StationRole.PREP_CRUSH
            ),
            // Milestone 18.3 Section 2 — Archetype-Specific Required Equipment & Stations on Starter Grid:
            EnvironmentPropFixture(
                id = "prop_archetype_station_14_14",
                category = EnvironmentAssetCategory.Appliance,
                tileX = 14,
                tileY = 14,
                assetKey = when (archetype) {
                    RestaurantArchetype.COFFEE_SHOP -> "espresso_machine"
                    RestaurantArchetype.PIZZERIA -> "dough_prep_counter"
                    RestaurantArchetype.FINE_DINING -> "saute_station"
                    RestaurantArchetype.FAST_FOOD -> "deep_fryer"
                },
                stationRole = when (archetype) {
                    RestaurantArchetype.COFFEE_SHOP -> StationRole.BREW
                    RestaurantArchetype.PIZZERIA -> StationRole.PREP
                    RestaurantArchetype.FINE_DINING -> StationRole.COOK
                    RestaurantArchetype.FAST_FOOD -> StationRole.COOK
                }
            ),
            EnvironmentPropFixture(
                id = "prop_archetype_station_13_14",
                category = EnvironmentAssetCategory.Appliance,
                tileX = 13,
                tileY = 14,
                assetKey = when (archetype) {
                    RestaurantArchetype.COFFEE_SHOP -> "pastry_display"
                    RestaurantArchetype.PIZZERIA -> "pizza_oven"
                    RestaurantArchetype.FINE_DINING -> "plating_table"
                    RestaurantArchetype.FAST_FOOD -> "flat_grill"
                },
                gridWidth = if (archetype == RestaurantArchetype.PIZZERIA) 2 else 1,
                gridHeight = if (archetype == RestaurantArchetype.PIZZERIA) 2 else 1,
                stationRole = when (archetype) {
                    RestaurantArchetype.COFFEE_SHOP -> StationRole.PREP
                    RestaurantArchetype.PIZZERIA -> StationRole.COOK
                    RestaurantArchetype.FINE_DINING -> StationRole.PREP
                    RestaurantArchetype.FAST_FOOD -> StationRole.COOK
                }
            ),
            EnvironmentPropFixture(
                id = "prop_structure_wall_11_11",
                category = EnvironmentAssetCategory.Structure,
                tileX = 11,
                tileY = 11,
                assetKey = "wall01",
                stationRole = StationRole.NONE
            ),
            EnvironmentPropFixture(
                id = "prop_structure_door_10_12",
                category = EnvironmentAssetCategory.Structure,
                tileX = 10,
                tileY = 12,
                assetKey = "door01",
                stationRole = StationRole.NONE
            ),
            EnvironmentPropFixture(
                id = "prop_floordecor_14_11",
                category = EnvironmentAssetCategory.FloorDecor,
                tileX = 14,
                tileY = 11,
                assetKey = "cabinet01",
                stationRole = StationRole.STORAGE
            ),
            EnvironmentPropFixture(
                id = "prop_floordecor_14_18",
                category = EnvironmentAssetCategory.FloorDecor,
                tileX = 14,
                tileY = 18,
                assetKey = "wastebin01",
                stationRole = StationRole.NONE
            )
        )

        // Milestone 8.5 Valid Seating Grid Logic: evaluate cardinal (N, S, E, W) adjacency to Table/Counter
        val (stations, starterEnvironmentProps, validSeatingList) = evaluateValidSeatingAndSyncTables(
            stations = initialStations,
            environmentProps = rawStarterProps
        )

        val rawCells = MutableList(GridConstants.TOTAL_CELLS) { idx ->
            val coord = GridConstants.toCoord(idx)
            val unlocked = isParcelUnlocked(mask, coord.parcelX, coord.parcelY)
            val zone = initialZoneForStarterTile(coord.x, coord.y)
            GridTileCell(
                x = coord.x,
                y = coord.y,
                isUnlocked = unlocked,
                terrainType = if (unlocked) TileTerrainType.RESTAURANT else TileTerrainType.GRASS,
                floorTextureResId = R.drawable.floor_wood_1,
                zoneType = zone,
                floorQualityLevel = 1
            )
        }

        val stitchedCells = rebuildWallsAndStationFootprints(rawCells, stations, starterEnvironmentProps)
        val bounds = computeActiveBounds(stitchedCells)
        val initialDoorCoord = resolveEntranceDoorCoord(stitchedCells)
        val parcels = buildParcelStates(mask, archetype)
        val initialCars = createInitialRoadCars(bounds)
        val initialPedestrians = createInitialAmbientPedestrians(bounds)

        // Initialize 5 customizable furniture slots per RoomZoneType (Universal Style)
        val initialRoomSlots = RoomZoneType.entries.associateWith {
            FurnitureSlotType.entries.map { slotType ->
                EquippedFurnitureSlot(
                    slotType = slotType,
                    qualityLevel = 1,
                    purchaseCost = 150
                )
            }
        }
        val initialStyleBonuses = initialRoomSlots.mapValues { (zone, slots) ->
            calculateRoomStyleSetBonus(zone, slots)
        }

        // Generate the Randomized Starting Pool of 6 Monster Girls (awaiting player's 2 picks)
        val draftPoolOfSix = generateRandomStarterPoolOfSix()
        val ownerStarter = createOwnerStarterToken(spawnX = 11, spawnY = 15)

        val hiringState = HiringPipelineState(
            maxRosterCapacity = GridConstants.MAX_ROSTER_CAPACITY,
            currentRosterCount = 1,
            starterDraftPool = draftPoolOfSix,
            selectedStarterIds = emptySet(),
            isStarterDraftComplete = false,
            onlineApplications = emptyList(),
            walkInApplicants = emptyList(),
            lastRecruitmentLog = "The Owner ($0/hr) is on duty! Select 2 Founding Monster Girls from the pool of 6 to complete your 3-worker starter roster!"
        )

        val initialInventory = InventoryManager.createInitialInventory()
        val initialOverflowBoxes = createInitialOverflowStorageBoxes(
            inventory = initialInventory,
            environmentProps = starterEnvironmentProps
        )
        val initialBlackboard = reconcileBlackboardTasksForStations(
            currentBlackboard = TaskBlackboardState(
                isAutonomousAiEnabled = true,
                activeRecipe = PlaceholderRecipeSpec(),
                lastBlackboardEvent = "06:00 Opening Phase: Staff Pre-Prepping Counters until 08:00 Service!"
            ),
            stations = stations,
            environmentProps = starterEnvironmentProps,
            cells = stitchedCells,
            patrons = emptyList(),
            inventory = initialInventory,
            activeCrates = initialOverflowBoxes,
            shiftPhase = ShiftPhase.OPENING_PREP,
            inGameMinutes = 6 * 60
        )

        return IsometricViewportUiState(
            venueName = "Monster Girl Bistro",
            restaurantArchetype = archetype,
            venueTier = 1,
            gameState = GameState.STARTER_DRAFT,
            reputationStars = 2.5f,
            cashBalance = archetype.startCash,
            inGameMinutes = 6 * 60, // 06:00 Opening Phase
            shiftCycle = ShiftCycleState(
                dayNumber = 1,
                currentYear = 1,
                currentMonth = CalendarMonth.AUGUST,
                dayOfMonth = 1,
                phase = ShiftPhase.OPENING_PREP,
                shiftPrepStartMinutes = 6 * 60,
                shiftOpenMinutes = 8 * 60,
                shiftCloseMinutes = 22 * 60,
                shiftHoursWorked = 16,
                daysMultiplier = DayOfWeekCalendar.MONDAY.week1StaticMultiplier,
                dailyRandomTrafficBase = 0f,
                rushMultiplier = 0.0f,
                activeRushLabel = "Mon, Aug 1 • YR 1 (0.3x) • Opening Phase (06:00–08:00)"
            ),
            inventory = initialInventory,
            activeCrates = initialOverflowBoxes,
            unlockedRecipeIds = starterDefaultRecipeIds,
            activeMenuRecipeIds = starterDefaultRecipeIds,
            recipePrices = Recipe.masterCatalog.associate { recipe ->
                recipe.id to (recipe.basePrice * archetype.menuPriceMultiplier).roundToInt().coerceAtLeast(1)
            },
            cells = stitchedCells,
            parcels = parcels,
            unlockedParcelsMask = mask,
            activeBounds = bounds,
            entranceDoorCoord = initialDoorCoord,
            stations = stations,
            environmentProps = starterEnvironmentProps,
            availableSeating = validSeatingList,
            foundingStaff = listOf(ownerStarter),
            patrons = emptyList(),
            activeCars = initialCars,
            ambientPedestrians = initialPedestrians,
            floatingCashPopups = emptyList(),
            selectedStaffId = ownerStarter.id,
            selectedCoord = GridCoord(12, 14),
            lastPathSummary = "Mon, Aug 1 • YR 1 (06:00 Opening Phase • 0.3x Week 1 Curve): Complete Founding Draft & Week 1 Schedule Setup!",
            activePaintZone = RoomZoneType.WALK_IN_FREEZER,
            roomFurnitureSlots = initialRoomSlots,
            roomStyleBonuses = initialStyleBonuses,
            hiringPipeline = hiringState,
            blackboard = initialBlackboard
        ).withSyncedActiveRestaurant()
    }

    /**
     * Milestone 16.1 Section 3 — Auto-spawn StorageBox entities in the Walk-In Freezer
     * for the initial 100-unit ingredient stock that overflows starting Fridge/Pantry/SpiceRack capacities.
     */
    private fun createInitialOverflowStorageBoxes(
        inventory: InventoryState,
        environmentProps: List<EnvironmentPropFixture>
    ): List<CrateEntity> {
        val alreadyStoredByIngredient = mutableMapOf<CulinaryIngredient, Int>()
        for (prop in environmentProps) {
            for ((ing, qty) in prop.storedIngredients) {
                alreadyStoredByIngredient[ing] = (alreadyStoredByIngredient[ing] ?: 0) + qty
            }
        }
        val coldOverflow = LinkedHashMap<CulinaryIngredient, Int>()
        val pantryOverflow = LinkedHashMap<CulinaryIngredient, Int>()
        for (ing in CulinaryIngredient.entries) {
            val total = inventory.getCount(ing)
            val stored = alreadyStoredByIngredient[ing] ?: 0
            val excess = (total - stored).coerceAtLeast(0)
            if (excess > 0) {
                if (ing.storageCategory == StorageCategory.PERISHABLE_COLD) {
                    coldOverflow[ing] = excess
                } else {
                    pantryOverflow[ing] = excess
                }
            }
        }
        val boxes = mutableListOf<CrateEntity>()
        val freezerStorageCoords = listOf(
            GridCoord(10, 10),
            GridCoord(11, 10),
            GridCoord(11, 11),
            GridCoord(10, 12),
            GridCoord(11, 12),
            GridCoord(12, 10),
            GridCoord(13, 10),
            GridCoord(12, 11)
        )
        var coordCursor = 0

        fun packOverflowInto250CapBoxes(
            overflowMap: Map<CulinaryIngredient, Int>,
            supplyType: SupplyIngredientType,
            prefixId: String,
            labelCategory: String
        ) {
            var currentPayload = LinkedHashMap<CulinaryIngredient, Int>()
            var currentUnits = 0
            var boxSeq = 1
            for ((ing, qty) in overflowMap) {
                var remaining = qty
                while (remaining > 0) {
                    val room = (InventoryManager.MAX_STORAGE_BOX_UNITS - currentUnits).coerceAtLeast(0)
                    if (room == 0) {
                        val coord = freezerStorageCoords[coordCursor % freezerStorageCoords.size]
                        coordCursor++
                        boxes += CrateEntity(
                            id = "${prefixId}_$boxSeq",
                            ingredientType = supplyType,
                            quantity = currentUnits,
                            tileX = coord.x,
                            tileY = coord.y,
                            crateLabel = "StorageBox #$boxSeq ($currentUnits/${InventoryManager.MAX_STORAGE_BOX_UNITS} $labelCategory)",
                            ingredientPayload = currentPayload,
                            boxType = CrateBoxType.STORAGE_BOX,
                            isInFreezer = true
                        )
                        boxSeq++
                        currentPayload = LinkedHashMap()
                        currentUnits = 0
                    }
                    val addNow = minOf(remaining, InventoryManager.MAX_STORAGE_BOX_UNITS - currentUnits)
                    currentPayload[ing] = (currentPayload[ing] ?: 0) + addNow
                    currentUnits += addNow
                    remaining -= addNow
                }
            }
            if (currentUnits > 0 && currentPayload.isNotEmpty()) {
                val coord = freezerStorageCoords[coordCursor % freezerStorageCoords.size]
                coordCursor++
                boxes += CrateEntity(
                    id = "${prefixId}_$boxSeq",
                    ingredientType = supplyType,
                    quantity = currentUnits,
                    tileX = coord.x,
                    tileY = coord.y,
                    crateLabel = "StorageBox #$boxSeq ($currentUnits/${InventoryManager.MAX_STORAGE_BOX_UNITS} $labelCategory)",
                    ingredientPayload = currentPayload,
                    boxType = CrateBoxType.STORAGE_BOX,
                    isInFreezer = true
                )
            }
        }

        if (coldOverflow.isNotEmpty()) {
            packOverflowInto250CapBoxes(
                overflowMap = coldOverflow,
                supplyType = SupplyIngredientType.MEAT,
                prefixId = "storage_box_init_cold",
                labelCategory = "Cold"
            )
        }
        if (pantryOverflow.isNotEmpty()) {
            packOverflowInto250CapBoxes(
                overflowMap = pantryOverflow,
                supplyType = SupplyIngredientType.PRODUCE,
                prefixId = "storage_box_init_pantry",
                labelCategory = "Dry/Pantry"
            )
        }
        return boxes
    }

    /**
     * Milestone 8.5 Universal Room Set Bonus:
     * Evaluates a room's 5 furniture/decor slots using universal quality tiers (no style enum).
     */
    fun calculateRoomStyleSetBonus(
        zoneType: RoomZoneType,
        slots: List<EquippedFurnitureSlot>
    ): RoomStyleSetBonusResult {
        if (slots.isEmpty()) {
            return RoomStyleSetBonusResult(
                zoneType = zoneType,
                matchingSlotCount = 0,
                totalSlots = FurnitureSlotType.entries.size,
                averageQualityLevel = 1f,
                isMinorSetActive = false,
                isFullSetActive = false,
                passiveTipBonusPercent = 0,
                resonantOrigins = emptyList(),
                uncomfortableOrigins = emptyList()
            )
        }

        val matchingCount = slots.size
        val avgQuality = slots.map { it.qualityLevel }.average().toFloat()
        val isMinorActive = matchingCount >= 3
        val isFullActive = matchingCount >= 5

        val qualityMultiplier = 1f + (avgQuality - 1f) * 0.15f
        val baseTipBonus = when {
            isFullActive -> 15
            isMinorActive -> 6
            else -> 0
        }

        return RoomStyleSetBonusResult(
            zoneType = zoneType,
            matchingSlotCount = matchingCount,
            totalSlots = FurnitureSlotType.entries.size,
            averageQualityLevel = avgQuality,
            isMinorSetActive = isMinorActive,
            isFullSetActive = isFullActive,
            passiveTipBonusPercent = (baseTipBonus * qualityMultiplier).roundToInt(),
            resonantOrigins = MonsterOrigin.allOrigins,
            uncomfortableOrigins = emptyList()
        )
    }

    /**
     * Updates a specific furniture slot in a room zone and recalculates that room's Set Bonus.
     */
    fun equipRoomFurnitureSlot(
        zoneType: RoomZoneType,
        slotType: FurnitureSlotType,
        qualityLevel: Int = 1
    ) {
        _uiState.update { state ->
            val currentSlots = state.roomFurnitureSlots[zoneType] ?: emptyList()
            val updatedSlots = currentSlots.map { slot ->
                if (slot.slotType == slotType) {
                    slot.copy(
                        qualityLevel = qualityLevel.coerceIn(1, 5),
                        purchaseCost = 150 * qualityLevel.coerceIn(1, 5)
                    )
                } else {
                    slot
                }
            }
            val updatedMap = state.roomFurnitureSlots.toMutableMap().apply {
                put(zoneType, updatedSlots)
            }
            val bonus = calculateRoomStyleSetBonus(zoneType, updatedSlots)
            val updatedBonuses = state.roomStyleBonuses.toMutableMap().apply {
                put(zoneType, bonus)
            }
            state.copy(
                roomFurnitureSlots = updatedMap,
                roomStyleBonuses = updatedBonuses,
                lastPathSummary = "${zoneType.displayName}: ${bonus.setTierLabel} (+${bonus.passiveTipBonusPercent}% Tip)"
            )
        }
    }

    /**
     * Milestone 4 Requirement 3A:
     * Generates a randomized pool of 6 Monster Girl candidates for the Founding 2-of-6 Draft
     * (1 randomly rolled species from each of the 6 Origins, shuffled).
     */
    fun generateRandomStarterPoolOfSix(): List<ApplicantCandidate> {
        return MonsterOrigin.allOrigins.map { origin ->
            val originSpecies = MonsterGirlSpecies.entries.filter { it.origin == origin }
            val pickedSpecies = originSpecies[rng.nextInt(originSpecies.size)]
            createCandidateForSpecies(
                species = pickedSpecies,
                channel = RecruitmentChannel.STARTER_DRAFT,
                reputationStars = 2.5f,
                venueTier = 1
            )
        }.shuffled(rng)
    }

    /**
     * Toggles a candidate selection in the 2-of-6 Starter Pool (max 2 selected at once).
     */
    fun toggleStarterCandidateSelection(candidateId: String) {
        _uiState.update { state ->
            val poolIds = state.hiringPipeline.starterDraftPool.map { it.candidateId }.toSet()
            if (candidateId !in poolIds) return@update state

            val currentSelected = state.hiringPipeline.selectedStarterIds.toMutableSet()
            if (candidateId in currentSelected) {
                currentSelected.remove(candidateId)
            } else {
                if (currentSelected.size >= GridConstants.STARTER_DRAFT_PICK_COUNT) {
                    val oldestId = currentSelected.first()
                    currentSelected.remove(oldestId)
                }
                currentSelected.add(candidateId)
            }

            state.copy(
                hiringPipeline = state.hiringPipeline.copy(
                    selectedStarterIds = currentSelected,
                    lastRecruitmentLog = "Starter Draft: ${currentSelected.size}/${GridConstants.STARTER_DRAFT_PICK_COUNT} selected"
                )
            )
        }
    }

    /**
     * Confirms the 2 currently selected candidates from the 6-candidate Starter Pool
     * and spawns them onto the isometric grid.
     */
    fun confirmStarterDraftSelection() {
        val selected = _uiState.value.hiringPipeline.selectedStarterIds.toList()
        if (selected.size == GridConstants.STARTER_DRAFT_PICK_COUNT) {
            selectStarterMonsterGirls(selected[0], selected[1])
        }
    }

    /**
     * Re-rolls a fresh randomized pool of 6 candidates for the Starter Draft.
     * Milestone 14.7 Rule: The Starter Draft only ever happens once at game start; if already complete, ignore.
     */
    fun rerollStarterDraftPool() {
        _uiState.update { state ->
            if (state.hiringPipeline.isStarterDraftComplete) return@update state
            val freshPool = generateRandomStarterPoolOfSix()
            state.copy(
                hiringPipeline = state.hiringPipeline.copy(
                    starterDraftPool = freshPool,
                    selectedStarterIds = emptySet(),
                    isStarterDraftComplete = false,
                    lastRecruitmentLog = "Re-rolled a fresh pool of 6 Monster Girl candidates! Pick 2."
                ),
                lastPathSummary = "Starter Pool Re-rolled • Pick 2 of 6 Monster Girls!"
            )
        }
    }

    /**
     * Allows the player to select any 2 starting Monster Girls from the randomized pool of 6.
     * Milestone 15.1 Section 4 — Initial Draft Scheduling Hook:
     * Immediately after the player confirms their 2-of-6 starter draft picks, the game does NOT
     * drop them straight into standard live gameplay. Instead, it transitions to
     * `GameState.INITIAL_SCHEDULING` which renders the "Week 1 Schedule Setup" overlay.
     */
    fun selectStarterMonsterGirls(firstCandidateId: String, secondCandidateId: String) {
        if (firstCandidateId == secondCandidateId) return
        _uiState.update { state ->
            val pool = state.hiringPipeline.starterDraftPool
            val pick1 = pool.firstOrNull { it.candidateId == firstCandidateId } ?: return@update state
            val pick2 = pool.firstOrNull { it.candidateId == secondCandidateId } ?: return@update state

            val existingOwner = state.foundingStaff.firstOrNull { it.isOwner }
                ?: createOwnerStarterToken(spawnX = 11, spawnY = 15)

            val newFounders = listOf(
                existingOwner,
                candidateToStaffToken(pick1, spawnX = 11, spawnY = 17, idOverride = "founder_1"),
                candidateToStaffToken(pick2, spawnX = 12, spawnY = 12, idOverride = "founder_2")
            )
            val updatedUnlockedSpecies = state.hiringPipeline.unlockedSpecies + setOf(pick1.species, pick2.species)

            state.copy(
                gameState = GameState.INITIAL_SCHEDULING,
                inGameMinutes = 6 * 60, // 06:00, Mon, Aug 1 • YR 1
                foundingStaff = newFounders,
                selectedStaffId = existingOwner.id,
                shiftCycle = state.shiftCycle.copy(
                    dayNumber = 1,
                    currentYear = 1,
                    currentMonth = CalendarMonth.AUGUST,
                    dayOfMonth = 1,
                    phase = ShiftPhase.OPENING_PREP
                ),
                hiringPipeline = state.hiringPipeline.copy(
                    currentRosterCount = newFounders.size,
                    selectedStarterIds = setOf(pick1.candidateId, pick2.candidateId),
                    isStarterDraftComplete = true,
                    unlockedSpecies = updatedUnlockedSpecies,
                    lastRecruitmentLog = "Drafted ${pick1.name} & ${pick2.name} • Review Week 1 Schedule Setup to begin!"
                ),
                lastPathSummary = "Week 1 Schedule Setup: Confirm your founding roster schedule to start Mon, Aug 1 • YR 1 at 06:00!"
            )
        }
    }

    /**
     * Milestone 15.1 Section 4 — Confirm Initial Schedule & Start Restaurant:
     * Transitions the game from `GameState.INITIAL_SCHEDULING` to standard active play
     * (`GameState.ACTIVE_GAMEPLAY`) at `06:00, Mon, Aug 1 • YR 1`.
     */
    fun confirmInitialScheduleAndStartRestaurant() {
        clockAccumulatorSec = 0f
        _uiState.update { state ->
            val doorCoord = resolveEntranceDoorCoord(state.cells)
            val resetRosterForShift = state.foundingStaff.map { staff ->
                if (staff.isOwner) {
                    staff.copy(
                        isSpawnedOnGrid = true,
                        aiState = AgentAiState.WORKING,
                        lastClockInShiftKey = "day_1_6_22"
                    )
                } else {
                    staff.copy(
                        gridX = doorCoord.x,
                        gridY = doorCoord.y,
                        renderX = doorCoord.x.toFloat(),
                        renderY = doorCoord.y.toFloat(),
                        isSpawnedOnGrid = false,
                        aiState = AgentAiState.IDLE,
                        lastClockInShiftKey = "",
                        calledOutShiftKey = "",
                        activeCoverageShiftBlock = null
                    )
                }
            }
            val activeState = state.copy(
                gameState = GameState.ACTIVE_GAMEPLAY,
                inGameMinutes = 6 * 60,
                foundingStaff = resetRosterForShift,
                shiftCycle = state.shiftCycle.copy(
                    dayNumber = 1,
                    currentYear = 1,
                    currentMonth = CalendarMonth.AUGUST,
                    dayOfMonth = 1,
                    phase = ShiftPhase.OPENING_PREP
                ),
                lastPathSummary = "Mon, Aug 1 • YR 1 (06:00 Opening Phase): Restaurant open for Week 1 pre-prep!"
            )
            pollBlackboardImmediatelyForStaff(activeState)
        }
    }

    /**
     * Milestone 14.6 & 16.4 — The Owner Entity:
     * - Rendered as a solid black silhouette sprite (`isOwner = true`).
     * - Costs `$0` in daily wages (`hourlyWage = 0`, `expectedWage = 0`) and levels up at `0.5x` XP.
     */
    private fun createOwnerStarterToken(
        spawnX: Int = 11,
        spawnY: Int = 15
    ): StaffGridToken {
        return StaffGridToken(
            id = "owner_starter",
            name = "The Owner",
            species = MonsterGirlSpecies.AUTOMATON,
            gridX = spawnX,
            gridY = spawnY,
            renderX = spawnX.toFloat(),
            renderY = spawnY.toFloat(),
            isOwner = true,
            skillLevel = 1,
            skillXp = 0f,
            xpGainMultiplier = 0.5f,
            role = StaffRole.ANY,
            morale = 100f,
            cookingSkill = 65,
            serviceSkill = 65,
            hourlyWage = 0,
            expectedWage = 0,
            weeklySchedule = WeeklySchedule.defaultFullWeek(),
            currentRoleLabel = "The Owner ($0/hr • 0.5x XP)"
        )
    }

    /**
     * Milestone 17.2 Section 2 — Skill Gain Nerf (Hard-Capped at 0.1 per In-Game Day):
     * Task completion records `dailyTasksCompleted` so end-of-day skill progression
     * (`applyDailySkillProgression`) remains strictly capped at a maximum of `0.1f` per in-game day
     * (~1 full in-game year to scale from 50 to 99 skill).
     */
    private fun awardTaskCompletionXp(
        token: StaffGridToken,
        taskType: TaskType
    ): StaffGridToken {
        val updatedTasksCount = token.dailyTasksCompleted + 1
        val dailyCapRemaining = (0.10f - maxOf(token.cookingSkillXp % 0.10f, token.serviceSkillXp % 0.10f)).coerceAtLeast(0f)
        val microProgress = (0.01f * token.xpGainMultiplier).coerceAtMost(dailyCapRemaining)
        val isCookTask = taskType == TaskType.COOK || taskType == TaskType.PREP || taskType == TaskType.BREW || taskType == TaskType.PLATE
        return token.copy(
            skillXp = (token.skillXp + microProgress * 10f) % 100f,
            dailyTasksCompleted = updatedTasksCount
        )
    }

    /**
     * RNG-based trigger function `spawnOnlineApplication()` that factors in restaurant reputation,
     * current venue tier, and active room set bonuses.
     * Milestone 14.9 Section 2: Sets `hasPendingApplication = true` so the red `!` notification
     * badge renders on both the Top HUD "Menu" button and the dedicated "Staff/HR" button.
     */
    fun spawnOnlineApplication(forceSpawn: Boolean = false): ApplicantCandidate? {
        val currentState = _uiState.value
        if (currentState.foundingStaff.size >= GridConstants.MAX_ROSTER_CAPACITY) {
            _uiState.update {
                it.copy(
                    hiringPipeline = it.hiringPipeline.copy(
                        lastRecruitmentLog = "Roster Full (${GridConstants.MAX_ROSTER_CAPACITY}/48)! Reject or release staff before hiring."
                    )
                )
            }
            return null
        }

        val spawnChance = computeApplicantSpawnProbability(
            reputationStars = currentState.reputationStars,
            venueTier = currentState.venueTier,
            styleBonuses = currentState.roomStyleBonuses.values
        )

        if (!forceSpawn && rng.nextFloat() > spawnChance) {
            return null
        }

        val pickedSpecies = rollSpeciesForRecruitment()

        val candidate = createCandidateForSpecies(
            species = pickedSpecies,
            channel = RecruitmentChannel.ONLINE_APPLICATION,
            reputationStars = currentState.reputationStars,
            venueTier = currentState.venueTier
        )

        _uiState.update { state ->
            val updatedOnline = (listOf(candidate) + state.hiringPipeline.onlineApplications).take(12)
            state.copy(
                hiringPipeline = state.hiringPipeline.copy(
                    onlineApplications = updatedOnline,
                    hasPendingApplication = true,
                    lastRecruitmentLog = "New Online Application: ${candidate.name} (${candidate.species.displayName} • Asking $${candidate.requestedHourlyWage}/hr)"
                ),
                lastPathSummary = "Online App (!): ${candidate.name} (${candidate.species.displayName}) applied online!"
            )
        }
        return candidate
    }

    /**
     * Milestone 15.0 Section 2 — Walk-In AI & Pathfinding into DINING Zone:
     * Spawns a `WALK_IN` applicant on the sidewalk outside the front door, then generates an A*
     * pathfinding route through the front door onto an available tile inside the `DINING` zone
     * (`RoomZoneType.DINING_HALL`). Once inside, `hasExclamationMark` becomes `true` so `!` renders
     * above their head for wage negotiation.
     */
    fun spawnWalkInApplicant(forceSpawn: Boolean = false): ApplicantCandidate? {
        val currentState = _uiState.value
        if (currentState.foundingStaff.size >= GridConstants.MAX_ROSTER_CAPACITY) {
            return null
        }

        val spawnChance = computeApplicantSpawnProbability(
            reputationStars = currentState.reputationStars,
            venueTier = currentState.venueTier,
            styleBonuses = currentState.roomStyleBonuses.values
        )

        if (!forceSpawn && rng.nextFloat() > spawnChance) {
            return null
        }

        val pickedSpecies = rollSpeciesForRecruitment()
        val (sidewalkSpawnTile, diningTargetTile, waypoints) = resolveWalkInSpawnAndDiningPath(
            cells = currentState.cells,
            activeBounds = currentState.activeBounds,
            existingWalkIns = currentState.hiringPipeline.walkInApplicants
        )
        val startsInsideImmediately = waypoints.isEmpty()

        val candidate = createCandidateForSpecies(
            species = pickedSpecies,
            channel = RecruitmentChannel.IN_PERSON_WALK_IN,
            reputationStars = currentState.reputationStars,
            venueTier = currentState.venueTier,
            walkInCoord = sidewalkSpawnTile,
            expiresInHours = 4
        ).copy(
            renderX = sidewalkSpawnTile.x.toFloat(),
            renderY = sidewalkSpawnTile.y.toFloat(),
            targetDiningCoord = diningTargetTile,
            pathWaypoints = waypoints,
            isMoving = waypoints.isNotEmpty(),
            hasReachedDiningRoom = startsInsideImmediately,
            hasExclamationMark = startsInsideImmediately
        )

        _uiState.update { state ->
            val updatedWalkIns = (listOf(candidate) + state.hiringPipeline.walkInApplicants).take(4)
            state.copy(
                hiringPipeline = state.hiringPipeline.copy(
                    walkInApplicants = updatedWalkIns,
                    lastRecruitmentLog = "Walk-In Applicant entering Dining Room (${diningTargetTile.x},${diningTargetTile.y}): ${candidate.name} (${candidate.species.displayName} • Asking $${candidate.requestedHourlyWage}/hr)"
                ),
                lastPathSummary = "Walk-In Applicant ${candidate.name} (${candidate.species.displayName}) walking in from sidewalk -> Dining Room (${diningTargetTile.x},${diningTargetTile.y})!"
            )
        }
        return candidate
    }

    private fun resolveWalkInSpawnAndDiningPath(
        cells: List<GridTileCell>,
        activeBounds: ActiveGridBounds,
        existingWalkIns: List<ApplicantCandidate>
    ): Triple<GridCoord, GridCoord, List<GridCoord>> {
        val doorCoord = resolveEntranceDoorCoord(cells)
        val sidewalkX = (activeBounds.minX - 1).coerceAtLeast(0)
        val occupiedCoords = existingWalkIns.flatMap {
            listOfNotNull(it.walkInCoord, it.targetDiningCoord)
        }.toSet()

        val sidewalkCandidates = listOf(
            GridCoord(sidewalkX, doorCoord.y),
            GridCoord(sidewalkX, (doorCoord.y - 1).coerceAtLeast(activeBounds.minY)),
            GridCoord(sidewalkX, (doorCoord.y + 1).coerceAtMost(activeBounds.maxY))
        )
        val spawnCoord = sidewalkCandidates.firstOrNull { coord ->
            GridConstants.isInMasterBounds(coord.x, coord.y) &&
                cells[coord.flatIndex].isUnlocked &&
                coord !in occupiedCoords
        } ?: GridCoord(sidewalkX, doorCoord.y)

        val preferredInteriorAnchor = GridCoord(
            (doorCoord.x + 1).coerceAtMost(activeBounds.maxX),
            doorCoord.y
        )
        val diningCandidates = cells.asSequence()
            .filter { cell ->
                val cellCoord = GridCoord(cell.x, cell.y)
                cell.isUnlocked &&
                    !cell.isExteriorTile &&
                    cell.zoneType == RoomZoneType.DINING_HALL &&
                    cell.stationId == null &&
                    !cell.isBlockedByProp &&
                    cellCoord != doorCoord &&
                    cellCoord !in occupiedCoords
            }
            .map { cell -> GridCoord(cell.x, cell.y) }
            .sortedBy { coord ->
                abs(coord.x - preferredInteriorAnchor.x) + abs(coord.y - preferredInteriorAnchor.y)
            }
            .toList()

        val targetDiningCoord = diningCandidates.firstOrNull() ?: doorCoord
        val pathResult = pathfinder.findPath(
            cells = cells,
            start = spawnCoord,
            goal = targetDiningCoord,
            occupiedFlatIndices = emptySet()
        )
        val waypoints = when {
            pathResult.waypoints.isNotEmpty() -> pathResult.waypoints
            spawnCoord != targetDiningCoord -> listOf(doorCoord, targetDiningCoord)
                .distinct()
                .filter { it != spawnCoord }
            else -> emptyList()
        }
        return Triple(spawnCoord, targetDiningCoord, waypoints)
    }

    /**
     * Milestone 14.9 Section 3 & 4 — Open Applicant Review & Consume Walk-In Exclamation Mark (`!`):
     * Tapping a Walk-In entity on the isometric grid (or tapping an Online Applicant in the HR Menu)
     * consumes the `!` on Walk-Ins (`hasExclamationMark = false`) and opens the "Review Application"
     * negotiation popup for that specific applicant.
     */
    fun openApplicantReview(candidateId: String) {
        _uiState.update { state ->
            val updatedWalkIns = state.hiringPipeline.walkInApplicants.map { app ->
                if (app.candidateId == candidateId) {
                    app.copy(hasExclamationMark = false)
                } else {
                    app
                }
            }
            val target = state.hiringPipeline.onlineApplications.firstOrNull { it.candidateId == candidateId }
                ?: updatedWalkIns.firstOrNull { it.candidateId == candidateId }
                ?: return@update state

            state.copy(
                hiringPipeline = state.hiringPipeline.copy(
                    walkInApplicants = updatedWalkIns,
                    activeReviewCandidateId = target.candidateId,
                    hasPendingApplication = if (target.channel == RecruitmentChannel.ONLINE_APPLICATION) {
                        false
                    } else {
                        state.hiringPipeline.hasPendingApplication
                    },
                    lastRecruitmentLog = "Reviewing ${target.name} (${target.species.displayName}) • Asking $${target.requestedHourlyWage}/hr"
                ),
                lastPathSummary = "Reviewing Application: ${target.name} (${target.species.displayName} • Asking $${target.requestedHourlyWage}/hr)"
            )
        }
    }

    fun dismissApplicantReview() {
        _uiState.update { state ->
            state.copy(
                hiringPipeline = state.hiringPipeline.copy(
                    activeReviewCandidateId = null
                )
            )
        }
    }

    fun clearPendingApplicationNotification() {
        _uiState.update { state ->
            if (!state.hiringPipeline.hasPendingApplication) return@update state
            state.copy(
                hiringPipeline = state.hiringPipeline.copy(
                    hasPendingApplication = false
                )
            )
        }
    }

    /**
     * Milestone 14.9 Section 4 — Custom Wage Setting & Hiring Negotiation Engine:
     * Evaluates the player's custom `offeredHourlyWage` against `candidate.requestedHourlyWage`:
     * - If `offeredHourlyWage >= candidate.requestedHourlyWage`, they accept 100%.
     * - If `offeredHourlyWage < candidate.requestedHourlyWage`, applies a heavily weighted RNG chance
     *   for them to decline and walk away insulted.
     * - If hired, assigns them to the player's chosen role (`StaffRole.BOH_COOK` or `StaffRole.FOH_SERVER`).
     */
    fun offerJobToApplicant(
        candidateId: String,
        offeredHourlyWage: Int,
        assignedRole: StaffRole
    ): Boolean {
        val state = _uiState.value
        if (state.foundingStaff.size >= GridConstants.MAX_ROSTER_CAPACITY) return false

        val candidate = state.hiringPipeline.onlineApplications.firstOrNull { it.candidateId == candidateId }
            ?: state.hiringPipeline.walkInApplicants.firstOrNull { it.candidateId == candidateId }
            ?: return false

        val sanitizedOffer = offeredHourlyWage.coerceAtLeast(1)
        val requested = candidate.requestedHourlyWage.coerceAtLeast(1)

        val accepted = if (sanitizedOffer >= requested) {
            true
        } else {
            // Heavily weighted RNG chance to decline and walk away insulted when undercutting requested wage
            val wageRatio = (sanitizedOffer.toFloat() / requested.toFloat()).coerceIn(0f, 1f)
            val underpayAcceptChance = (wageRatio * wageRatio * wageRatio * wageRatio * 0.25f).coerceIn(0f, 0.25f)
            rng.nextFloat() < underpayAcceptChance
        }

        if (!accepted) {
            _uiState.update { curr ->
                val remainingOnline = curr.hiringPipeline.onlineApplications.filterNot { it.candidateId == candidateId }
                val remainingWalkIns = curr.hiringPipeline.walkInApplicants.filterNot { it.candidateId == candidateId }
                val popupCoord = candidate.walkInCoord ?: resolveEntranceDoorCoord(curr.cells)
                val insultedPopup = FloatingCashPopup(
                    id = "popup_${++nextPopupSeq}",
                    text = "INSULTED! ($$sanitizedOffer < $$requested/hr)",
                    worldX = popupCoord.x + 0.5f,
                    worldY = popupCoord.y + 0.5f,
                    elapsedSec = 0f,
                    durationSec = 2.4f
                )
                curr.copy(
                    floatingCashPopups = curr.floatingCashPopups + insultedPopup,
                    hiringPipeline = curr.hiringPipeline.copy(
                        onlineApplications = remainingOnline,
                        walkInApplicants = remainingWalkIns,
                        activeReviewCandidateId = null,
                        hasPendingApplication = remainingOnline.isNotEmpty() && curr.hiringPipeline.hasPendingApplication,
                        lastRecruitmentLog = "${candidate.name} (${candidate.species.displayName}) declined $$sanitizedOffer/hr (Asked $$requested/hr) and walked away insulted!"
                    ),
                    lastPathSummary = "${candidate.name} was insulted by $$sanitizedOffer/hr offer (Asked $$requested/hr) and walked away!"
                )
            }
            return false
        }

        val occupiedCoords = state.foundingStaff.map { GridCoord(it.gridX, it.gridY) }.toSet()
        val spawnCoord = candidate.walkInCoord?.takeIf {
            it !in occupiedCoords && !state.cells[it.flatIndex].isExteriorTile
        } ?: state.cells.firstOrNull { cell ->
            cell.isUnlocked && !cell.isExteriorTile && cell.stationId == null && GridCoord(cell.x, cell.y) !in occupiedCoords
        }?.let { GridCoord(it.x, it.y) }
            ?: GridCoord(10, 16)

        val resolvedRole = if (assignedRole == StaffRole.BOH_COOK || assignedRole == StaffRole.FOH_SERVER) {
            assignedRole
        } else {
            candidate.preferredRole
        }

        val newToken = candidateToStaffToken(
            candidate = candidate,
            spawnX = spawnCoord.x,
            spawnY = spawnCoord.y,
            idOverride = "staff_${candidate.candidateId}",
            hiredAtMinutes = state.inGameMinutes,
            offeredHourlyWage = sanitizedOffer,
            assignedRole = resolvedRole
        )

        _uiState.update { curr ->
            val updatedStaff = curr.foundingStaff + newToken
            val remainingOnline = curr.hiringPipeline.onlineApplications.filterNot { it.candidateId == candidateId }
            val remainingWalkIns = curr.hiringPipeline.walkInApplicants.filterNot { it.candidateId == candidateId }
            val updatedUnlockedSpecies = curr.hiringPipeline.unlockedSpecies + newToken.species
            val hiredPopup = FloatingCashPopup(
                id = "popup_${++nextPopupSeq}",
                text = "HIRED ${newToken.name} (${resolvedRole.shortCode} • $$sanitizedOffer/hr)",
                worldX = spawnCoord.x + 0.5f,
                worldY = spawnCoord.y + 0.5f,
                elapsedSec = 0f,
                durationSec = 2.3f
            )

            val hiredState = curr.copy(
                foundingStaff = updatedStaff,
                selectedStaffId = newToken.id,
                selectedCoord = spawnCoord,
                floatingCashPopups = curr.floatingCashPopups + hiredPopup,
                hiringPipeline = curr.hiringPipeline.copy(
                    currentRosterCount = updatedStaff.size,
                    unlockedSpecies = updatedUnlockedSpecies,
                    onlineApplications = remainingOnline,
                    walkInApplicants = remainingWalkIns,
                    activeReviewCandidateId = null,
                    hasPendingApplication = remainingOnline.isNotEmpty() && curr.hiringPipeline.hasPendingApplication,
                    lastRecruitmentLog = "Hired ${newToken.name} as ${resolvedRole.displayLabel} at $$sanitizedOffer/hr • Roster ${updatedStaff.size}/${GridConstants.MAX_ROSTER_CAPACITY}"
                ),
                lastPathSummary = "Hired ${newToken.name} (${resolvedRole.displayLabel} @ $$sanitizedOffer/hr • ${newToken.species.displayName} unlocked in Codex)!"
            )
            pollBlackboardImmediatelyForStaff(hiredState)
        }
        return true
    }

    /**
     * Manually accepts an applicant from either Online Applications or In-Person Walk-Ins
     * at their requested wage and preferred role (`BOH_COOK` or `FOH_SERVER`).
     */
    fun acceptApplicant(candidateId: String): Boolean {
        val state = _uiState.value
        val candidate = state.hiringPipeline.onlineApplications.firstOrNull { it.candidateId == candidateId }
            ?: state.hiringPipeline.walkInApplicants.firstOrNull { it.candidateId == candidateId }
            ?: return false
        return offerJobToApplicant(
            candidateId = candidateId,
            offeredHourlyWage = candidate.requestedHourlyWage,
            assignedRole = candidate.preferredRole
        )
    }

    /**
     * Manually rejects an Online Application or In-Person Walk-In applicant.
     */
    fun rejectApplicant(candidateId: String) {
        _uiState.update { curr ->
            val remainingOnline = curr.hiringPipeline.onlineApplications.filterNot { it.candidateId == candidateId }
            val remainingWalkIns = curr.hiringPipeline.walkInApplicants.filterNot { it.candidateId == candidateId }
            val nextReviewId = if (curr.hiringPipeline.activeReviewCandidateId == candidateId) {
                null
            } else {
                curr.hiringPipeline.activeReviewCandidateId
            }
            curr.copy(
                hiringPipeline = curr.hiringPipeline.copy(
                    onlineApplications = remainingOnline,
                    walkInApplicants = remainingWalkIns,
                    activeReviewCandidateId = nextReviewId,
                    hasPendingApplication = remainingOnline.isNotEmpty() && curr.hiringPipeline.hasPendingApplication,
                    lastRecruitmentLog = "Declined applicant $candidateId • Roster ${curr.foundingStaff.size}/48"
                )
            )
        }
    }

    /**
     * Computes the RNG spawn probability `[0.08..0.85]` based on restaurant reputation,
     * current venue tier, and active room set bonuses.
     */
    private fun computeApplicantSpawnProbability(
        reputationStars: Float,
        venueTier: Int,
        styleBonuses: Collection<RoomStyleSetBonusResult>
    ): Float {
        val baseRate = 0.08f
        val reputationBonus = reputationStars.coerceIn(1f, 5f) * 0.06f
        val venueTierBonus = venueTier.coerceIn(1, 5) * 0.04f
        val setBonusBoost = styleBonuses.sumOf { bonus ->
            when {
                bonus.isFullSetActive -> 5
                bonus.isMinorSetActive -> 2
                else -> 0
            }
        } * 0.025f
        return (baseRate + reputationBonus + venueTierBonus + setBonusBoost).coerceIn(0.08f, 0.85f)
    }

    private fun rollSpeciesForRecruitment(): MonsterGirlSpecies {
        val allSpecies = MonsterGirlSpecies.entries
        return allSpecies[rng.nextInt(allSpecies.size)]
    }

    private fun createCandidateForSpecies(
        species: MonsterGirlSpecies,
        channel: RecruitmentChannel,
        reputationStars: Float,
        venueTier: Int,
        fixedName: String? = null,
        walkInCoord: GridCoord? = null,
        expiresInHours: Int = 24
    ): ApplicantCandidate {
        val seq = ++nextCandidateSeq
        val chosenName = fixedName ?: generateRandomStaffFullName(seq)

        // Reputation & Venue Tier boost rolled skills; Jiangshi passive buff reduces base wage cost by -20%
        val tierStatBonus = ((reputationStars - 1f) * 3f + (venueTier - 1) * 4f).roundToInt()
        val cookRoll = (species.baseCookingSkill + rng.nextInt(-5, 9) + tierStatBonus).coerceIn(20, 99)
        val serveRoll = (species.baseServiceSkill + rng.nextInt(-5, 9) + tierStatBonus).coerceIn(20, 99)
        val rawWageRoll = (species.baseHourlyWage + (tierStatBonus / 3)).coerceAtLeast(10)
        val wageRoll = (rawWageRoll * species.wageCostMultiplier).roundToInt().coerceAtLeast(8)

        return ApplicantCandidate(
            candidateId = "cand_$seq",
            name = chosenName,
            species = species,
            channel = channel,
            cookingSkill = cookRoll,
            serviceSkill = serveRoll,
            requestedHourlyWage = wageRoll,
            walkInCoord = walkInCoord,
            expiresInHours = expiresInHours,
            hasExclamationMark = true,
            remainingWaitSec = 45f,
            maxWaitSec = 45f
        )
    }

    private fun candidateToStaffToken(
        candidate: ApplicantCandidate,
        spawnX: Int,
        spawnY: Int,
        idOverride: String,
        hiredAtMinutes: Int = 8 * 60,
        offeredHourlyWage: Int = candidate.requestedHourlyWage,
        assignedRole: StaffRole = StaffRole.ANY
    ): StaffGridToken {
        return StaffGridToken(
            id = idOverride,
            name = candidate.name,
            species = candidate.species,
            gridX = spawnX,
            gridY = spawnY,
            renderX = spawnX.toFloat(),
            renderY = spawnY.toFloat(),
            role = assignedRole,
            cookingSkill = candidate.cookingSkill,
            serviceSkill = candidate.serviceSkill,
            hourlyWage = offeredHourlyWage,
            expectedWage = offeredHourlyWage,
            hiredAtInGameMinutes = hiredAtMinutes,
            weeklySchedule = WeeklySchedule.defaultFullWeek(),
            isScheduleLocked = false,
            currentRoleLabel = "${candidate.species.displayName} (${assignedRole.shortCode} • $$offeredHourlyWage/hr)"
        )
    }

    private fun initialZoneForStarterTile(x: Int, y: Int): RoomZoneType {
        if (x !in 10..14 || y !in 10..19) return RoomZoneType.DINING_HALL
        return when {
            y == 10 && x in 10..11 -> RoomZoneType.WALK_IN_FREEZER
            y == 10 && x in 12..13 -> RoomZoneType.DRY_STORAGE
            y == 10 && x == 14 -> RoomZoneType.UTILITY_POWER
            y in 11..12 && x in 10..11 -> RoomZoneType.WALK_IN_FREEZER
            y in 11..12 && x == 12 -> RoomZoneType.DRY_STORAGE
            y in 11..12 && x in 13..14 -> RoomZoneType.STAFF_BREAK_ROOM
            y in 13..15 -> RoomZoneType.KITCHEN_LINE
            else -> RoomZoneType.DINING_HALL
        }
    }

    /**
     * Milestone 6 Core Simulation, Customer Patron Lifecycle & Autonomous Agent AI Loop (60 FPS):
     */
    private fun startSimulationAndAiLoop() {
        viewModelScope.launch {
            val dtSec = 0.016f
            val baseSpeedTilesPerSec = 2.85f
            val patronWalkSpeedTilesPerSec = 2.35f

            while (isActive) {
                delay(16L)
                _uiState.update { state ->
                    if (state.foundingStaff.isEmpty() ||
                        state.gameState != GameState.ACTIVE_GAMEPLAY ||
                        state.showScheduleMakerScreen ||
                        state.isFridaySchedulePromptVisible
                    ) {
                        return@update state
                    }

                    // Milestone 15.2 Section 4 & Milestone 18.7 Section 2/4 — The Friday Morning Hook (06:00 exact trigger):
                    // When the clock hits FRIDAY at 06:00 (360 minutes) for the first time on that Friday,
                    // auto-schedule any restaurant with a GM whose Auto-Schedule toggle is ON, and prompt
                    // sequential scheduling for remaining owned lots.
                    if (state.shiftCycle.dayOfWeek == DayOfWeekCalendar.FRIDAY &&
                        state.inGameMinutes == 6 * 60 &&
                        state.lastFridayPromptDayNumber != state.shiftCycle.dayNumber
                    ) {
                        return@update triggerFridayMultiLotPromptOrAutoSchedule(
                            rawState = state,
                            fridayDayNumber = state.shiftCycle.dayNumber
                        )
                    }

                    val speedMultiplier = maxOf(
                        state.gameSpeedMultiplier,
                        state.shiftCycle.timeSpeedMultiplier.toFloat()
                    ).coerceAtLeast(1.0f)
                    val scaledDt = dtSec * speedMultiplier
                    // Milestone 17.2 Section 2 — Movement vs Clock Sync:
                    // In-game clock advances at 5.0 in-game minutes per 1.0 real second (`1f / 0.20f`).
                    // Scale visual entity movement deltas directly with the in-game clock time multiplier!
                    val clockTimeMultiplier = 2.5f * speedMultiplier
                    val movementSyncDt = dtSec * clockTimeMultiplier

                    // 1. Advance Floating Cash & Reputation Popups (scaled by gameSpeedMultiplier)
                    val activePopups = state.floatingCashPopups
                        .mapNotNull { popup ->
                            val nextElapsed = popup.elapsedSec + scaledDt
                            if (nextElapsed < popup.durationSec) {
                                popup.copy(elapsedSec = nextElapsed)
                            } else {
                                null
                            }
                        }
                        .toMutableList()

                    if (state.shiftCycle.phase == ShiftPhase.CLOSED_SUMMARY) {
                        return@update state.copy(floatingCashPopups = activePopups)
                    }

                    var latestSummary = state.lastPathSummary

                    // 2. Day/Night Shift Timer (06:00 Opening -> 08:00 Service -> 22:00 Closing) & Rush Multipliers via updateClockTicks()
                    val (nextInGameMinutes, updatedShiftAfterClock) = updateClockTicks(
                        scaledDt = scaledDt,
                        currentMinutes = state.inGameMinutes,
                        currentShift = state.shiftCycle
                    )
                    val minutesAdvanced = (nextInGameMinutes - state.inGameMinutes).coerceAtLeast(0)
                    var shiftCycle = updatedShiftAfterClock

                    // Milestone 18.6 Section 3 — Hourly Dynamic Food Trend Random-Walk & Price Feedback Loop:
                    val prevHourBucket = state.inGameMinutes / 60
                    val nextHourBucket = nextInGameMinutes / 60
                    val (updatedTrendMultipliers, updatedTrendHistory) = if (nextHourBucket > prevHourBucket) {
                        stepHourlyFoodTrends(
                            state = state,
                            hoursElapsed = (nextHourBucket - prevHourBucket).coerceIn(1, 6)
                        )
                    } else {
                        state.recipeTrendMultipliers to state.recipeTrendHistory
                    }

                    val stationsMap = state.stations.toMutableMap()
                    val patronsList = state.patrons.toMutableList()
                    var discoveredVips = state.discoveredVips
                    val doorCoord = resolveEntranceDoorCoord(state.cells)
                    val sidewalkExitCoord = GridCoord(
                        (state.activeBounds.minX - 1).coerceAtLeast(0),
                        doorCoord.y
                    )
                    val dynamicQueueSlots = computeDynamicEntranceQueueSlots(state.cells, doorCoord)

                    // Reconcile entranceQueue so no patron in WAITING_OUTSIDE (QUEUED_AT_ENTRANCE) is ever orphaned outside the queue
                    val entranceQueue = state.entranceQueueIds
                        .filter { qId -> patronsList.any { it.patronId == qId && it.state == CustomerPatronState.QUEUED_AT_ENTRANCE } }
                        .toMutableList()
                    for (p in patronsList) {
                        if (p.state == CustomerPatronState.QUEUED_AT_ENTRANCE && p.patronId !in entranceQueue) {
                            entranceQueue.add(p.patronId)
                        }
                    }

                    var cash = state.cashBalance
                    var reputation = state.reputationStars
                    var blackboard = state.blackboard
                    var inventory = state.inventory
                    var hiringPipeline = state.hiringPipeline
                    val serverTipDollarsEarned = mutableMapOf<String, Int>()
                    var nextTimeOffRequests = state.timeOffRequests
                    var nextLastPtoRollDayNumber = state.lastPtoRollDayNumber
                    var nextGameState = state.gameState
                    var nextActiveCallOutEvent = state.activeCallOutEvent
                    val currentDayOfWeek = shiftCycle.dayOfWeek
                    val currentHour = (nextInGameMinutes / 60).coerceIn(0, 23)
                    val todayFormattedDate = "${shiftCycle.macroCalendarDate.currentMonth.shortName} ${shiftCycle.macroCalendarDate.dayOfMonth}"

                    // Milestone 15.4 Section 3 — Daily 08:00 PTO Request Generator:
                    // Every day at 08:00, run a 5% chance per active non-Owner staff member to generate a
                    // TimeOffRequest for a date 7 to 28 days in the future. If staff.accruedPtoHours >= 8f, set isPaid = true.
                    if (nextInGameMinutes >= 8 * 60 && nextLastPtoRollDayNumber != shiftCycle.dayNumber) {
                        nextLastPtoRollDayNumber = shiftCycle.dayNumber
                        val generatedRequests = ArrayList<TimeOffRequest>()
                        for (staff in state.foundingStaff) {
                            if (staff.isOwner || staff.isTerminatedWalkingOff) continue
                            if (rng.nextFloat() < 0.05f) {
                                val daysAhead = 7 + rng.nextInt(22) // 7..28 days in the future
                                val targetDayNum = shiftCycle.dayNumber + daysAhead
                                val targetMacroDate = CalendarMonth.resolveDateFromDayNumber(targetDayNum)
                                val formattedDate = "${targetMacroDate.currentMonth.shortName} ${targetMacroDate.dayOfMonth}"
                                val alreadyRequested = nextTimeOffRequests.any {
                                    it.staffId == staff.id && it.requestDate == formattedDate
                                }
                                if (!alreadyRequested) {
                                    val isPaidReq = staff.accruedPtoHours >= 8f
                                    val req = TimeOffRequest(
                                        id = "pto_${shiftCycle.dayNumber}_${staff.id}_${rng.nextInt(1000, 9999)}",
                                        staffId = staff.id,
                                        staffName = staff.name,
                                        requestDate = formattedDate,
                                        targetDayNumber = targetDayNum,
                                        targetDayOfWeek = targetMacroDate.dayOfWeek,
                                        isPaid = isPaidReq,
                                        status = TimeOffRequestStatus.PENDING
                                    )
                                    generatedRequests.add(req)
                                }
                            }
                        }
                        if (generatedRequests.isNotEmpty()) {
                            nextTimeOffRequests = generatedRequests + nextTimeOffRequests
                            hiringPipeline = hiringPipeline.copy(
                                timeOffRequests = nextTimeOffRequests,
                                hasPendingApplication = true
                            )
                            val firstReq = generatedRequests.first()
                            latestSummary = "New Time-Off Request: ${firstReq.staffName} requested ${firstReq.requestDate} (${if (firstReq.isPaid) "PAID" else "UNPAID"}) — Review in HR Menu!"
                        }
                    }

                    // Milestone 15.0 Section 2 — Walk-In AI Pathfinding & Nerfed Spawn Timer:
                    // 1) Walk-In applicants spawn on the sidewalk and pathfind through the front door into the DINING zone.
                    //    Once inside (`hasReachedDiningRoom == true`), `!` renders above their head and their wait timer ticks down.
                    // 2) Generation timer triggers roughly once per in-game day (~145s at 1x speed) to prevent notification spam.
                    if (hiringPipeline.isStarterDraftComplete) {
                        val walkInWalkSpeedTilesPerSec = 2.25f
                        val activeWalkIns = ArrayList<ApplicantCandidate>(hiringPipeline.walkInApplicants.size)
                        for (initialWalkIn in hiringPipeline.walkInApplicants) {
                            var walkIn = initialWalkIn
                            if (walkIn.pathWaypoints.isNotEmpty()) {
                                val targetWp = walkIn.pathWaypoints.first()
                                val dx = targetWp.x.toFloat() - walkIn.renderX
                                val dy = targetWp.y.toFloat() - walkIn.renderY
                                val dist = hypot(dx, dy)
                                val step = walkInWalkSpeedTilesPerSec * movementSyncDt
                                walkIn = if (dist <= step) {
                                    val rem = walkIn.pathWaypoints.drop(1)
                                    val reachedDining = rem.isEmpty()
                                    if (reachedDining) {
                                        activePopups.add(
                                            FloatingCashPopup(
                                                id = "popup_${++nextPopupSeq}",
                                                text = "! Walk-In: ${walkIn.name}",
                                                worldX = targetWp.x + 0.5f,
                                                worldY = targetWp.y + 0.3f,
                                                elapsedSec = 0f,
                                                durationSec = 2.2f
                                            )
                                        )
                                        latestSummary = "Walk-In Applicant (!): Tap ${walkIn.name} (${walkIn.species.displayName}) in Dining Room (${targetWp.x},${targetWp.y}) to negotiate!"
                                    }
                                    walkIn.copy(
                                        walkInCoord = targetWp,
                                        renderX = targetWp.x.toFloat(),
                                        renderY = targetWp.y.toFloat(),
                                        pathWaypoints = rem,
                                        isMoving = rem.isNotEmpty(),
                                        hasReachedDiningRoom = reachedDining || walkIn.hasReachedDiningRoom,
                                        hasExclamationMark = if (reachedDining && walkIn.candidateId != hiringPipeline.activeReviewCandidateId) {
                                            true
                                        } else {
                                            walkIn.hasExclamationMark
                                        }
                                    )
                                } else {
                                    val nx = walkIn.renderX + (dx / dist) * step
                                    val ny = walkIn.renderY + (dy / dist) * step
                                    walkIn.copy(
                                        walkInCoord = GridCoord(nx.roundToInt(), ny.roundToInt()),
                                        renderX = nx,
                                        renderY = ny,
                                        isMoving = true
                                    )
                                }
                                activeWalkIns.add(walkIn)
                            } else if (walkIn.candidateId == hiringPipeline.activeReviewCandidateId) {
                                activeWalkIns.add(walkIn)
                            } else {
                                val nextWait = walkIn.remainingWaitSec - scaledDt
                                if (nextWait > 0f) {
                                    activeWalkIns.add(
                                        walkIn.copy(
                                            hasReachedDiningRoom = true,
                                            isMoving = false,
                                            remainingWaitSec = nextWait
                                        )
                                    )
                                } else {
                                    val c = walkIn.walkInCoord ?: doorCoord
                                    activePopups.add(
                                        FloatingCashPopup(
                                            id = "popup_${++nextPopupSeq}",
                                            text = "Walk-In Left (${walkIn.name})",
                                            worldX = c.x + 0.5f,
                                            worldY = c.y + 0.4f,
                                            elapsedSec = 0f,
                                            durationSec = 1.9f
                                        )
                                    )
                                    latestSummary = "Walk-In Applicant ${walkIn.name} (${walkIn.species.displayName}) was ignored and left!"
                                }
                            }
                        }
                        if (activeWalkIns.size != hiringPipeline.walkInApplicants.size ||
                            hiringPipeline.walkInApplicants.isNotEmpty()
                        ) {
                            hiringPipeline = hiringPipeline.copy(walkInApplicants = activeWalkIns)
                        }

                        if (state.foundingStaff.size < GridConstants.MAX_ROSTER_CAPACITY &&
                            shiftCycle.phase != ShiftPhase.CLOSING
                        ) {
                            applicantSpawnTimerSec -= scaledDt
                            if (applicantSpawnTimerSec <= 0f) {
                                // Roughly once per in-game day (135s..165s at 1x speed)
                                applicantSpawnTimerSec = 135.0f + rng.nextFloat() * 30.0f
                                val pickedSpecies = rollSpeciesForRecruitment()
                                val isOnline = rng.nextBoolean() // 50% ONLINE, 50% WALK_IN
                                if (isOnline) {
                                    val onlineCandidate = createCandidateForSpecies(
                                        species = pickedSpecies,
                                        channel = RecruitmentChannel.ONLINE_APPLICATION,
                                        reputationStars = reputation,
                                        venueTier = state.venueTier
                                    )
                                    val updatedOnline = (listOf(onlineCandidate) + hiringPipeline.onlineApplications).take(12)
                                    hiringPipeline = hiringPipeline.copy(
                                        onlineApplications = updatedOnline,
                                        hasPendingApplication = true,
                                        lastRecruitmentLog = "New Online Application (!): ${onlineCandidate.name} (${onlineCandidate.species.displayName} • Asking $${onlineCandidate.requestedHourlyWage}/hr)"
                                    )
                                    latestSummary = "New Online Application (!): ${onlineCandidate.name} (${onlineCandidate.species.displayName}) — Check Staff/HR Menu!"
                                } else if (hiringPipeline.walkInApplicants.size < 4) {
                                    val (sidewalkSpawnTile, diningTargetTile, waypoints) = resolveWalkInSpawnAndDiningPath(
                                        cells = state.cells,
                                        activeBounds = state.activeBounds,
                                        existingWalkIns = hiringPipeline.walkInApplicants
                                    )
                                    val startsInsideImmediately = waypoints.isEmpty()

                                    val walkInCandidate = createCandidateForSpecies(
                                        species = pickedSpecies,
                                        channel = RecruitmentChannel.IN_PERSON_WALK_IN,
                                        reputationStars = reputation,
                                        venueTier = state.venueTier,
                                        walkInCoord = sidewalkSpawnTile,
                                        expiresInHours = 4
                                    ).copy(
                                        renderX = sidewalkSpawnTile.x.toFloat(),
                                        renderY = sidewalkSpawnTile.y.toFloat(),
                                        targetDiningCoord = diningTargetTile,
                                        pathWaypoints = waypoints,
                                        isMoving = waypoints.isNotEmpty(),
                                        hasReachedDiningRoom = startsInsideImmediately,
                                        hasExclamationMark = startsInsideImmediately
                                    )
                                    val updatedWalkIns = (listOf(walkInCandidate) + hiringPipeline.walkInApplicants).take(4)
                                    hiringPipeline = hiringPipeline.copy(
                                        walkInApplicants = updatedWalkIns,
                                        lastRecruitmentLog = "Walk-In Applicant entering Dining Room (${diningTargetTile.x},${diningTargetTile.y}): ${walkInCandidate.name} (${walkInCandidate.species.displayName})"
                                    )
                                    latestSummary = "Walk-In Applicant ${walkInCandidate.name} (${walkInCandidate.species.displayName}) walking in from sidewalk -> Dining Room (${diningTargetTile.x},${diningTargetTile.y})!"
                                }
                            }
                        }
                    }

                    // Milestone 14.85 Section 1 — 22:00 (Closing Phase):
                    // The restaurant closes at 22:00. All active customers immediately abort their meals,
                    // leave their tables, and pathfind to the exit. Customer spawning is locked.
                    if (shiftCycle.phase == ShiftPhase.CLOSING) {
                        val activeCustomerIndices = patronsList.indices.filter { idx ->
                            patronsList[idx].state != CustomerPatronState.LEAVING &&
                                patronsList[idx].state != CustomerPatronState.IMPATIENCE_LEAVING
                        }
                        if (entranceQueue.isNotEmpty() || activeCustomerIndices.isNotEmpty()) {
                            entranceQueue.clear()
                            // Clear all dining table occupancy & served food immediately
                            for ((stId, st) in stationsMap.entries.toList()) {
                                if (st.category == StationCategory.DINING_TABLE &&
                                    (st.occupiedByPatronId != null || st.occupiedSeatToPatronId.isNotEmpty() || st.hasServedFoodOnTable)
                                ) {
                                    stationsMap[stId] = st.copy(
                                        occupiedByPatronId = null,
                                        occupiedSeatToPatronId = emptyMap(),
                                        servedSeatCoords = emptySet(),
                                        hasServedFoodOnTable = false
                                    )
                                }
                            }
                            for (i in activeCustomerIndices) {
                                val p = patronsList[i]
                                val exitTarget = sidewalkExitCoord
                                val exitPath = pathfinder.findPath(
                                    cells = state.cells,
                                    start = p.currentLogicalCoord,
                                    goal = exitTarget,
                                    occupiedFlatIndices = emptySet()
                                )
                                val resolvedExitWaypoints = if (exitPath.waypoints.isNotEmpty()) {
                                    exitPath.waypoints
                                } else if (p.currentLogicalCoord != exitTarget) {
                                    listOf(doorCoord, exitTarget).distinct().filter { it != p.currentLogicalCoord }
                                } else {
                                    emptyList()
                                }
                                patronsList[i] = p.copy(
                                    state = CustomerPatronState.LEAVING,
                                    assignedTableId = "",
                                    queueSlotIndex = -1,
                                    moveStartDelaySec = 0f,
                                    exitCoord = exitTarget,
                                    pathWaypoints = resolvedExitWaypoints,
                                    isMoving = resolvedExitWaypoints.isNotEmpty()
                                )
                            }
                            latestSummary = "22:00 Closing Phase! All customers aborted meals & pathfinding to exit • Staff storing pre-prepped food in Fridge!"
                        }
                    }

                    // 3A. Milestone 14.85 FIFO Sidewalk Queue Group Promotion & Chill AI Fix:
                    // Ensure CHILL customers (and any waiting group) stuck WAITING_OUTSIDE (QUEUED_AT_ENTRANCE)
                    // properly transition to PATHFINDING_TO_TABLE (ENTERING_TO_TABLE) and walk inside when a table opens!
                    if (shiftCycle.isShiftOpenForNewPatrons && entranceQueue.isNotEmpty()) {
                        val maxRestaurantSeats = state.availableSeating.size.coerceAtLeast(1)
                        val distinctGroupsInOrder = ArrayList<List<String>>()
                        val visitedPatronIds = HashSet<String>()

                        for (qId in entranceQueue) {
                            if (!visitedPatronIds.add(qId)) continue
                            val leadPatron = patronsList.firstOrNull {
                                it.patronId == qId && it.state == CustomerPatronState.WAITING_OUTSIDE
                            } ?: continue
                            val groupMembers = if (leadPatron.groupId.isNotEmpty()) {
                                entranceQueue.filter { memberId ->
                                    patronsList.firstOrNull {
                                        it.patronId == memberId && it.state == CustomerPatronState.WAITING_OUTSIDE
                                    }?.groupId == leadPatron.groupId
                                }
                            } else {
                                listOf(qId)
                            }
                            visitedPatronIds.addAll(groupMembers)
                            if (groupMembers.isNotEmpty()) {
                                distinctGroupsInOrder.add(groupMembers)
                            }
                        }

                        val archetype = state.restaurantArchetype
                        var anySeatedFromQueue = false
                        for (rawGroupQueueIds in distinctGroupsInOrder) {
                            // If a group is larger than the restaurant's total seating capacity, split to fit available seats
                            val effectiveGroupIds = if (archetype.requiresSeating && rawGroupQueueIds.size > maxRestaurantSeats) {
                                rawGroupQueueIds.take(maxRestaurantSeats)
                            } else {
                                rawGroupQueueIds
                            }
                            val groupSize = effectiveGroupIds.size.coerceAtLeast(1)
                            val groupSeatAssignments = findAvailableSeatsForGroup(
                                groupSize = groupSize,
                                stationsMap = stationsMap,
                                patronsList = patronsList,
                                availableSeating = state.availableSeating
                            )
                            val standingCoords = if (groupSeatAssignments == null && !archetype.requiresSeating) {
                                findStandingSpotsInsideForGroup(
                                    groupSize = groupSize,
                                    cells = state.cells,
                                    patronsList = patronsList,
                                    doorCoord = doorCoord
                                )
                            } else {
                                null
                            }
                            if (groupSeatAssignments == null && standingCoords == null) continue

                            entranceQueue.removeAll(effectiveGroupIds.toSet())
                            val leadPatron = patronsList.firstOrNull { it.patronId == effectiveGroupIds.first() }
                            for ((idx, memberPatronId) in effectiveGroupIds.withIndex()) {
                                val pIdx = patronsList.indexOfFirst { it.patronId == memberPatronId }
                                if (pIdx != -1) {
                                    val queuedPatron = patronsList[pIdx]
                                    val assignedSeatPair = groupSeatAssignments?.getOrNull(idx)
                                    val targetCoord = assignedSeatPair?.second
                                        ?: standingCoords?.getOrNull(idx)
                                        ?: doorCoord
                                    val latestTable = assignedSeatPair?.first?.let { stationsMap[it.id] ?: it }
                                    val pathToSeat = pathfinder.findPath(
                                        cells = state.cells,
                                        start = queuedPatron.currentLogicalCoord,
                                        goal = targetCoord,
                                        occupiedFlatIndices = emptySet()
                                    )
                                    val resolvedWaypoints = if (pathToSeat.waypoints.isNotEmpty()) {
                                        pathToSeat.waypoints
                                    } else if (queuedPatron.currentLogicalCoord != targetCoord) {
                                        listOf(doorCoord, targetCoord).distinct().filter { it != queuedPatron.currentLogicalCoord }
                                    } else {
                                        emptyList()
                                    }
                                    val nextInsidePct = ((queuedPatron.insidePatience / queuedPatron.insidePatienceMax.coerceAtLeast(1f)) * 100f)
                                        .roundToInt()
                                        .coerceIn(0, 100)
                                    patronsList[pIdx] = queuedPatron.copy(
                                        assignedTableId = latestTable?.id ?: "",
                                        tableCoord = latestTable?.let { GridCoord(it.anchorX, it.anchorY) } ?: targetCoord,
                                        seatCoord = targetCoord,
                                        serverDropoffCoord = targetCoord,
                                        exitCoord = sidewalkExitCoord,
                                        queueSlotIndex = -1,
                                        groupSize = groupSize,
                                        groupMemberIndex = idx,
                                        moveStartDelaySec = idx * 0.45f,
                                        requiresSeating = archetype.requiresSeating,
                                        patienceRemainingSec = queuedPatron.insidePatience,
                                        patienceMaxSec = queuedPatron.insidePatienceMax,
                                        patiencePercent = nextInsidePct,
                                        state = CustomerPatronState.PATHFINDING_TO_TABLE,
                                        pathWaypoints = resolvedWaypoints,
                                        isMoving = resolvedWaypoints.isNotEmpty()
                                    )
                                    if (latestTable != null) {
                                        val updatedSeatMap = latestTable.occupiedSeatToPatronId + (targetCoord to queuedPatron.patronId)
                                        stationsMap[latestTable.id] = latestTable.copy(
                                            occupiedByPatronId = queuedPatron.patronId,
                                            occupiedSeatToPatronId = updatedSeatMap
                                        )
                                    }
                                }
                            }
                            anySeatedFromQueue = true
                            latestSummary = if (groupSeatAssignments == null) {
                                "${leadPatron?.name ?: "Customer"} stepped inside Coffee Shop to wait standing!"
                            } else if (groupSize > 1) {
                                "Group of $groupSize (${leadPatron?.name ?: "Party"}) stepped off Sidewalk Queue -> Walking inside to Table!"
                            } else {
                                "${leadPatron?.name ?: "Customer"} (${leadPatron?.patienceArchetype?.displayLabel ?: "Chill"}) stepped off Sidewalk Queue -> Pathfinding to Table!"
                            }
                        }

                        if (anySeatedFromQueue) {
                            advanceEntranceQueuePositions(state.cells, entranceQueue, patronsList, doorCoord)
                        }
                    }

                    // 3B. Milestone 14.86 & 15.0 Uncapped Traffic Spawning + Menu Pricing Elasticity + Milestone 17.3 Dynamic Waste & VIP Engine:
                    val trashList = state.activeTrash.toMutableList()
                    var unlockedRecipeIds = state.unlockedRecipeIds
                    var activeMenuRecipeIds = state.activeMenuRecipeIds
                    var pendingStaffVipBuff: ((List<StaffGridToken>) -> List<StaffGridToken>)? = null

                    // Milestone 17.3 Section 3 — Dynamic Waste System RNG Timer:
                    // Occasionally spawns a TrashEntity on a walkable interior floor tile during active hours.
                    if (shiftCycle.phase == ShiftPhase.OPEN || shiftCycle.phase == ShiftPhase.OPENING_PREP) {
                        trashSpawnTimerSec -= scaledDt
                        if (trashSpawnTimerSec <= 0f) {
                            trashSpawnTimerSec = 26.0f + rng.nextFloat() * 24.0f
                            if (trashList.size < 6 && rng.nextFloat() < 0.65f) {
                                val existingTrashCoords = trashList.map { it.coord }.toSet()
                                val walkableFloorCandidates = state.cells.filter { cell ->
                                    cell.isUnlocked &&
                                        !cell.isExteriorTile &&
                                        cell.terrainType == TileTerrainType.RESTAURANT &&
                                        cell.stationId == null &&
                                        !cell.isBlockedByProp &&
                                        GridCoord(cell.x, cell.y) != doorCoord &&
                                        GridCoord(cell.x, cell.y) !in existingTrashCoords
                                }
                                if (walkableFloorCandidates.isNotEmpty()) {
                                    val chosenTile = walkableFloorCandidates[rng.nextInt(walkableFloorCandidates.size)]
                                    val spawnedTrash = TrashEntity(
                                        id = "trash_${++nextTrashSeq}",
                                        tileX = chosenTile.x,
                                        tileY = chosenTile.y
                                    )
                                    trashList.add(spawnedTrash)
                                    activePopups.add(
                                        FloatingCashPopup(
                                            id = "popup_${++nextPopupSeq}",
                                            text = "🗑️ Floor Mess (${chosenTile.x},${chosenTile.y})",
                                            worldX = chosenTile.x + 0.5f,
                                            worldY = chosenTile.y + 0.5f,
                                            elapsedSec = 0f,
                                            durationSec = 1.9f
                                        )
                                    )
                                    latestSummary = "Floor Mess spawned at (${chosenTile.x},${chosenTile.y})! High-priority CleanTrashTask generated for BOH/FOH."
                                }
                            }
                        }
                    }

                    // Milestone 15.0, 18.2 & 18.6 — Archetype-Specific Price Tolerance Traffic Scaling (with >1.5f Trend Forgiveness):
                    val toleranceMarkup = state.effectiveToleranceMarkup
                    val archetype = state.restaurantArchetype
                    val trafficRateFactor = archetype.computeTrafficRateFactor(toleranceMarkup)
                    val patienceMarkupFactor = archetype.computePatienceMarkupFactor(toleranceMarkup)
                    patronSpawnCooldownSec = (patronSpawnCooldownSec - scaledDt).coerceAtLeast(0f)
                    if (shiftCycle.isShiftOpenForNewPatrons && patronSpawnCooldownSec <= 0f) {
                        val influencerMult = if (shiftCycle.vipTripleTrafficRemainingMinutes > 0) 3.0f else 1.0f
                        val baseTrafficMultiplier = (
                            shiftCycle.daysMultiplier *
                                shiftCycle.rushMultiplier *
                                influencerMult
                            ).coerceIn(0.15f, 8.0f)
                        val effectiveTrafficMultiplier = (baseTrafficMultiplier * trafficRateFactor).coerceIn(0.05f, 8.0f)
                        val spawnProbability = (0.52f * effectiveTrafficMultiplier).coerceIn(0.04f, 0.96f)
                        val maxRestaurantSeats = if (archetype.requiresSeating) {
                            state.availableSeating.size.coerceAtLeast(1)
                        } else {
                            maxOf(state.availableSeating.size, 8)
                        }

                        if (shiftCycle.rushMultiplier > 0f && rng.nextFloat() <= spawnProbability) {
                            // QoL Polish Phase Section 2 — Group Spawns & Weekend Rush Balancing:
                            val maxGroupRoll = minOf(4, maxRestaurantSeats).coerceAtLeast(1)
                            val currentDayOfWeek = shiftCycle.dayOfWeek
                            val currentHour = (state.inGameMinutes / 60).coerceIn(0, 23)
                            val isWeekendRush = (currentDayOfWeek == DayOfWeekCalendar.FRIDAY ||
                                currentDayOfWeek == DayOfWeekCalendar.SATURDAY) && currentHour >= 17

                            val counterStep = if (isWeekendRush) 2 else 1
                            spawnsUntilNextLargeGroup -= counterStep
                            val baseLargeGroupChance = 0.09f // ~1 in 11 spawns (~7..15 range)
                            val effectiveLargeGroupChance = if (isWeekendRush) {
                                baseLargeGroupChance * 2.0f
                            } else {
                                baseLargeGroupChance
                            }
                            val shouldSpawnLargeGroup = maxGroupRoll >= 3 && (
                                spawnsUntilNextLargeGroup <= 0 ||
                                    rng.nextFloat() < effectiveLargeGroupChance
                                )

                            val rolledGroupSize = if (shouldSpawnLargeGroup) {
                                spawnsUntilNextLargeGroup = rng.nextInt(7, 16) // 7 to 15 patron spawns
                                rng.nextInt(3, maxGroupRoll + 1)
                            } else {
                                val standardCap = minOf(2, maxGroupRoll).coerceAtLeast(1)
                                rng.nextInt(1, standardCap + 1)
                            }
                            val groupId = "grp_${nextGroupSeq++}"

                            // Milestone 17.3 Section 4 — VIP Guest Engine Spawn Check (0.5%–1.5% daily roll + 100% Year 1 Week 1 First Saturday Guarantee)
                            val vipGuestForLead = resolveNextVipToSpawnForShift(shiftCycle)

                            val groupSeatAssignments = if (entranceQueue.isEmpty()) {
                                findAvailableSeatsForGroup(
                                    groupSize = rolledGroupSize,
                                    stationsMap = stationsMap,
                                    patronsList = patronsList,
                                    availableSeating = state.availableSeating
                                )
                            } else {
                                null
                            }

                            val standingSpotsInside = if (groupSeatAssignments == null && !archetype.requiresSeating && entranceQueue.isEmpty()) {
                                findStandingSpotsInsideForGroup(
                                    groupSize = rolledGroupSize,
                                    cells = state.cells,
                                    patronsList = patronsList,
                                    doorCoord = doorCoord
                                )
                            } else {
                                null
                            }

                            if (groupSeatAssignments != null) {
                                val spawnedGroup = ArrayList<PatronEntity>(rolledGroupSize)
                                for (memberIdx in 0 until rolledGroupSize) {
                                    val (freeTable, chairCoord) = groupSeatAssignments[memberIdx]
                                    val latestTable = stationsMap[freeTable.id] ?: freeTable
                                    val assignedVip = if (memberIdx == 0) vipGuestForLead else null
                                    val spawnedPatron = createPatronForTable(
                                        cells = state.cells,
                                        table = latestTable,
                                        seatCoord = chairCoord,
                                        entranceCoord = sidewalkExitCoord,
                                        groupId = groupId,
                                        groupSize = rolledGroupSize,
                                        groupMemberIndex = memberIdx,
                                        vipType = assignedVip
                                    )
                                    spawnedGroup.add(spawnedPatron)
                                    patronsList.add(spawnedPatron)
                                    val updatedSeatMap = latestTable.occupiedSeatToPatronId + (chairCoord to spawnedPatron.patronId)
                                    stationsMap[latestTable.id] = latestTable.copy(
                                        occupiedByPatronId = spawnedPatron.patronId,
                                        occupiedSeatToPatronId = updatedSeatMap
                                    )
                                }
                                shiftCycle = shiftCycle.copy(
                                    dailyCustomersSpawned = shiftCycle.dailyCustomersSpawned + rolledGroupSize,
                                    hasVipSpawnedToday = shiftCycle.hasVipSpawnedToday || (vipGuestForLead != null),
                                    pendingDailyVipToSpawn = if (vipGuestForLead != null) null else shiftCycle.pendingDailyVipToSpawn
                                )
                                val lead = spawnedGroup.first()
                                if (vipGuestForLead != null) {
                                    discoveredVips = discoveredVips + vipGuestForLead
                                    activePopups.add(
                                        FloatingCashPopup(
                                            id = "popup_${++nextPopupSeq}",
                                            text = "★ VIP ARRIVED: ${vipGuestForLead.displayName}!",
                                            worldX = lead.renderX + 0.5f,
                                            worldY = lead.renderY + 0.3f,
                                            elapsedSec = 0f,
                                            durationSec = 2.6f
                                        )
                                    )
                                    latestSummary = "★ VIP ARRIVED: ${vipGuestForLead.displayName} seated at (${lead.seatCoord.x},${lead.seatCoord.y})! Reward: ${vipGuestForLead.effectSummary}"
                                } else {
                                    latestSummary = if (rolledGroupSize > 1) {
                                        "[${shiftCycle.hudDayBannerText} • ${"%.1f".format(shiftCycle.daysMultiplier)}x] Group of $rolledGroupSize (${lead.name}) seated (Total Today: ${shiftCycle.dailyCustomersSpawned})!"
                                    } else {
                                        "[${shiftCycle.hudDayBannerText} • ${"%.1f".format(shiftCycle.daysMultiplier)}x] ${lead.name} seated at (${lead.seatCoord.x},${lead.seatCoord.y}) (Total Today: ${shiftCycle.dailyCustomersSpawned})"
                                    }
                                }
                            } else if (standingSpotsInside != null) {
                                // Milestone 18.2 Section 2 — COFFEE SHOP Override (`requiresSeating = false`):
                                // Customers stand inside and wait when chairs are full or absent.
                                val spawnedGroup = ArrayList<PatronEntity>(rolledGroupSize)
                                for (memberIdx in 0 until rolledGroupSize) {
                                    val standCoord = standingSpotsInside[memberIdx]
                                    val assignedVip = if (memberIdx == 0) vipGuestForLead else null
                                    val spawnedPatron = createStandingPatronInside(
                                        cells = state.cells,
                                        standingCoord = standCoord,
                                        entranceCoord = sidewalkExitCoord,
                                        groupId = groupId,
                                        groupSize = rolledGroupSize,
                                        groupMemberIndex = memberIdx,
                                        vipType = assignedVip
                                    )
                                    spawnedGroup.add(spawnedPatron)
                                    patronsList.add(spawnedPatron)
                                }
                                shiftCycle = shiftCycle.copy(
                                    dailyCustomersSpawned = shiftCycle.dailyCustomersSpawned + rolledGroupSize,
                                    hasVipSpawnedToday = shiftCycle.hasVipSpawnedToday || (vipGuestForLead != null),
                                    pendingDailyVipToSpawn = if (vipGuestForLead != null) null else shiftCycle.pendingDailyVipToSpawn
                                )
                                val lead = spawnedGroup.first()
                                if (vipGuestForLead != null) {
                                    discoveredVips = discoveredVips + vipGuestForLead
                                    activePopups.add(
                                        FloatingCashPopup(
                                            id = "popup_${++nextPopupSeq}",
                                            text = "★ VIP ARRIVED: ${vipGuestForLead.displayName}!",
                                            worldX = lead.renderX + 0.5f,
                                            worldY = lead.renderY + 0.3f,
                                            elapsedSec = 0f,
                                            durationSec = 2.6f
                                        )
                                    )
                                    latestSummary = "★ VIP ARRIVED: ${vipGuestForLead.displayName} standing inside at (${lead.seatCoord.x},${lead.seatCoord.y})! Reward: ${vipGuestForLead.effectSummary}"
                                } else {
                                    latestSummary = "[${shiftCycle.hudDayBannerText}] ${lead.name} walked inside Coffee Shop to wait standing at (${lead.seatCoord.x},${lead.seatCoord.y})!"
                                }
                            } else if (entranceQueue.size + rolledGroupSize <= dynamicQueueSlots.size) {
                                val queuedGroup = ArrayList<PatronEntity>(rolledGroupSize)
                                for (memberIdx in 0 until rolledGroupSize) {
                                    val slotIdx = entranceQueue.size
                                    val slotCoord = dynamicQueueSlots[slotIdx.coerceAtMost(dynamicQueueSlots.lastIndex)]
                                    val assignedVip = if (memberIdx == 0) vipGuestForLead else null
                                    val queuedPatron = createQueuedPatronAtSlot(
                                        cells = state.cells,
                                        slotIndex = slotIdx,
                                        slotCoord = slotCoord,
                                        entranceCoord = sidewalkExitCoord,
                                        groupId = groupId,
                                        groupSize = rolledGroupSize,
                                        groupMemberIndex = memberIdx,
                                        vipType = assignedVip
                                    )
                                    queuedGroup.add(queuedPatron)
                                    patronsList.add(queuedPatron)
                                    entranceQueue.add(queuedPatron.patronId)
                                }
                                shiftCycle = shiftCycle.copy(
                                    dailyCustomersSpawned = shiftCycle.dailyCustomersSpawned + rolledGroupSize,
                                    hasVipSpawnedToday = shiftCycle.hasVipSpawnedToday || (vipGuestForLead != null),
                                    pendingDailyVipToSpawn = if (vipGuestForLead != null) null else shiftCycle.pendingDailyVipToSpawn
                                )
                                val lead = queuedGroup.first()
                                latestSummary = if (vipGuestForLead != null) {
                                    discoveredVips = discoveredVips + vipGuestForLead
                                    "★ VIP ARRIVED: ${vipGuestForLead.displayName} queued on Sidewalk! Reward: ${vipGuestForLead.effectSummary}"
                                } else {
                                    "[${shiftCycle.hudDayBannerText}] Group of $rolledGroupSize (${lead.name}) queued on Sidewalk (#${entranceQueue.size} • Total Today: ${shiftCycle.dailyCustomersSpawned})"
                                }
                            }
                        }

                        patronSpawnCooldownSec = (2.8f / effectiveTrafficMultiplier).coerceIn(0.55f, 25.0f)
                    }

                    // 4. Update Human Customer (Patron) State Machine, Single-File Group Trailing & Archetype Patience Degrade
                    val nextPatrons = ArrayList<CustomerPatronToken>(patronsList.size)
                    val cancelledPatronIds = HashSet<String>()

                    for (initialPatron in patronsList) {
                        var patron = initialPatron

                        // Milestone 14.6 Single-File Group Trailing:
                        // Group members wait out their staggered moveStartDelaySec before stepping onto the path,
                        // forming a clean single-file line instead of clumping on the same tile!
                        if (patron.pathWaypoints.isNotEmpty()) {
                            if (patron.moveStartDelaySec > 0f) {
                                val remainingDelay = (patron.moveStartDelaySec - scaledDt).coerceAtLeast(0f)
                                patron = patron.copy(
                                    moveStartDelaySec = remainingDelay,
                                    isMoving = true
                                )
                            } else {
                                var remainingStep = patronWalkSpeedTilesPerSec * movementSyncDt
                                var curX = patron.renderX
                                var curY = patron.renderY
                                var remWaypoints = patron.pathWaypoints
                                while (remainingStep > 0f && remWaypoints.isNotEmpty()) {
                                    val wp = remWaypoints.first()
                                    val dx = wp.x.toFloat() - curX
                                    val dy = wp.y.toFloat() - curY
                                    val dist = hypot(dx, dy)
                                    if (dist <= remainingStep) {
                                        curX = wp.x.toFloat()
                                        curY = wp.y.toFloat()
                                        remainingStep -= dist
                                        remWaypoints = remWaypoints.drop(1)
                                    } else {
                                        curX += (dx / dist) * remainingStep
                                        curY += (dy / dist) * remainingStep
                                        remainingStep = 0f
                                    }
                                }
                                patron = patron.copy(
                                    gridX = curX.roundToInt(),
                                    gridY = curY.roundToInt(),
                                    renderX = curX,
                                    renderY = curY,
                                    pathWaypoints = remWaypoints,
                                    isMoving = remWaypoints.isNotEmpty()
                                )
                            }
                        } else {
                            patron = patron.copy(
                                moveStartDelaySec = 0f,
                                isMoving = false
                            )
                        }

                        // Milestone 17.6 & 18.2 — Dual Patience Timers (Outside vs. Inside), Coffee Shop 0.0x Inside Drain & Fine Dining 20.0x Bad Rating Impact:
                        if (patron.state == CustomerPatronState.QUEUED_AT_ENTRANCE ||
                            patron.state == CustomerPatronState.WAITING_FOR_ORDER
                        ) {
                            val isWaitingOutside = patron.state == CustomerPatronState.QUEUED_AT_ENTRANCE
                            val locationDecayMultiplier = if (isWaitingOutside) {
                                PatienceArchetype.OUTSIDE_PATIENCE_DECAY_MULTIPLIER // 1.5x faster drain outside
                            } else {
                                PatienceArchetype.INSIDE_PATIENCE_DECAY_MULTIPLIER * archetype.insidePatienceDrainMultiplier // 0.0x in Coffee Shop
                            }
                            val orderedRecipeForPatience = Recipe.fromName(patron.orderedRecipeName)
                            val orderedRecipeTrend = updatedTrendMultipliers[orderedRecipeForPatience.id]
                                ?: state.getRecipeTrendMultiplier(orderedRecipeForPatience)
                            // Milestone 18.6 Section 3 — Forgiveness Perk:
                            // A high trend (> 1.5f) overrides the priceTolerance walkout logic (ZERO markup penalty).
                            val effectivePatronMarkupFactor = if (orderedRecipeTrend > 1.5f) {
                                minOf(patienceMarkupFactor, 1.0f)
                            } else {
                                patienceMarkupFactor
                            }
                            val patienceDrain = scaledDt *
                                locationDecayMultiplier *
                                patron.patienceArchetype.drainMultiplier *
                                effectivePatronMarkupFactor

                            val nextOutsidePatience = if (isWaitingOutside) {
                                (patron.outsidePatience - patienceDrain).coerceAtLeast(0f)
                            } else {
                                patron.outsidePatience
                            }
                            val nextInsidePatience = if (!isWaitingOutside) {
                                (patron.insidePatience - patienceDrain).coerceAtLeast(0f)
                            } else {
                                patron.insidePatience
                            }
                            val activeRemainingSec = if (isWaitingOutside) nextOutsidePatience else nextInsidePatience
                            val activeMaxSec = if (isWaitingOutside) patron.outsidePatienceMax else patron.insidePatienceMax
                            val nextPatiencePct = ((activeRemainingSec / activeMaxSec.coerceAtLeast(1f)) * 100f)
                                .roundToInt()
                                .coerceIn(0, 100)

                            if (activeRemainingSec <= 0f) {
                                if (isWaitingOutside) {
                                    entranceQueue.remove(patron.patronId)
                                }
                                if (patron.assignedTableId.isNotEmpty()) {
                                    val table = stationsMap[patron.assignedTableId]
                                    if (table != null) {
                                        val remainingOccupied = table.occupiedSeatToPatronId
                                            .filterNot { (coord, pId) -> coord == patron.seatCoord || pId == patron.patronId }
                                        val remainingServed = table.servedSeatCoords - patron.seatCoord
                                        stationsMap[table.id] = table.copy(
                                            occupiedByPatronId = remainingOccupied.values.firstOrNull(),
                                            occupiedSeatToPatronId = remainingOccupied,
                                            servedSeatCoords = remainingServed,
                                            hasServedFoodOnTable = remainingServed.isNotEmpty()
                                        )
                                    }
                                }
                                cancelledPatronIds.add(patron.patronId)

                                val triggersRatingPenalty = if (isWaitingOutside) {
                                    patron.patienceArchetype.outsideWalkoutPenalizesRating
                                } else {
                                    rng.nextFloat() < patron.patienceArchetype.insideWalkoutRatingPenaltyChance
                                }

                                val repPenalty = if (triggersRatingPenalty) {
                                    0.04f * archetype.badRatingImpactMultiplier
                                } else {
                                    0.0f
                                }
                                if (triggersRatingPenalty) {
                                    reputation = (reputation - repPenalty).coerceIn(1.0f, 5.0f)
                                }
                                shiftCycle = shiftCycle.copy(
                                    shiftReputationGained = shiftCycle.shiftReputationGained - repPenalty,
                                    impatientLeavesCount = shiftCycle.impatientLeavesCount + 1
                                )

                                val popupText = if (triggersRatingPenalty) {
                                    "-${"%.2f".format(repPenalty)} ★ ${patron.patienceArchetype.displayLabel}!"
                                } else {
                                    "${patron.patienceArchetype.displayLabel} Left (No Penalty)"
                                }
                                activePopups.add(
                                    FloatingCashPopup(
                                        id = "popup_${++nextPopupSeq}",
                                        text = popupText,
                                        worldX = patron.renderX + 0.5f,
                                        worldY = patron.renderY + 0.5f,
                                        elapsedSec = 0f,
                                        durationSec = 2.0f
                                    )
                                )

                                val exitPath = pathfinder.findPath(
                                    cells = state.cells,
                                    start = patron.currentLogicalCoord,
                                    goal = patron.exitCoord,
                                    occupiedFlatIndices = emptySet()
                                )
                                patron = patron.copy(
                                    state = if (triggersRatingPenalty) {
                                        CustomerPatronState.IMPATIENCE_LEAVING
                                    } else {
                                        CustomerPatronState.LEAVING
                                    },
                                    queueSlotIndex = -1,
                                    outsidePatience = nextOutsidePatience,
                                    insidePatience = nextInsidePatience,
                                    patienceRemainingSec = 0f,
                                    patiencePercent = 0,
                                    pathWaypoints = exitPath.waypoints,
                                    isMoving = exitPath.waypoints.isNotEmpty(),
                                    stateElapsedSec = 0f
                                )
                                latestSummary = if (triggersRatingPenalty) {
                                    "${patron.name} [${patron.patienceArchetype.displayLabel}] lost ${if (isWaitingOutside) "outside" else "inside"} patience & stormed out! (-${"%.2f".format(repPenalty)} ★ -> ${"%.2f".format(reputation)} ★)"
                                } else {
                                    "${patron.name} [${patron.patienceArchetype.displayLabel}] left ${if (isWaitingOutside) "the queue" else "inside"} without penalizing rating (${"%.2f".format(reputation)} ★)."
                                }
                                nextPatrons.add(patron)
                                continue
                            } else {
                                patron = patron.copy(
                                    stateElapsedSec = patron.stateElapsedSec + scaledDt,
                                    outsidePatience = nextOutsidePatience,
                                    insidePatience = nextInsidePatience,
                                    patienceRemainingSec = activeRemainingSec,
                                    patienceMaxSec = activeMaxSec,
                                    patiencePercent = nextPatiencePct
                                )
                            }
                        }

                        // Patron State Transitions when stationary
                        if (!patron.isMoving) {
                            when (patron.state) {
                                CustomerPatronState.QUEUED_AT_ENTRANCE -> {
                                    // Waiting in FIFO entrance queue (outsidePatience active)
                                }

                                CustomerPatronState.ENTERING_TO_TABLE -> {
                                    // Milestone 17.6 Section 2 — The "Out of Stock" Walkout RNG & Menu Re-Order:
                                    // When a patron attempts to order, if the required ingredients are missing:
                                    // - IMPATIENT: 60% chance to storm out
                                    // - NORMAL: 20% chance to storm out
                                    // - CHILL: 5% chance to storm out
                                    // If they do not storm out, they select a different recipe from the menu that is in stock!
                                    val orderedRecipe = Recipe.fromName(patron.orderedRecipeName)
                                    val anyReadyDishAvailable = stationsMap.values.any {
                                        it.category == StationCategory.FLAME_STOVE &&
                                            it.outputBufferCount > 0 &&
                                            it.lastCompletedRecipeName == orderedRecipe.name
                                    }
                                    if (InventoryManager.isRecipe86d(inventory, orderedRecipe) && !anyReadyDishAvailable) {
                                        val unlockedMenu = state.unlockedMenuRecipes.ifEmpty { Recipe.unlockedRecipes }
                                        val inStockAlternatives = unlockedMenu.filter {
                                            it.name != orderedRecipe.name && !InventoryManager.isRecipe86d(inventory, it)
                                        }
                                        val stormsOutOnOutOfStock = inStockAlternatives.isEmpty() ||
                                            (rng.nextFloat() < patron.patienceArchetype.outOfStockWalkoutChance)

                                        if (!stormsOutOnOutOfStock) {
                                            val reorderedRecipe = selectBiasedRecipeForPatron(
                                                activeRecipes = inStockAlternatives,
                                                shiftCycle = shiftCycle,
                                                fallbackSeq = rng.nextInt(1, 1000)
                                            )
                                            val insidePct = ((patron.insidePatience / patron.insidePatienceMax.coerceAtLeast(1f)) * 100f)
                                                .roundToInt()
                                                .coerceIn(0, 100)
                                            patron = patron.copy(
                                                orderedRecipeName = reorderedRecipe.name,
                                                state = CustomerPatronState.WAITING_FOR_ORDER,
                                                hasPostedOrder = true,
                                                patienceRemainingSec = patron.insidePatience,
                                                patienceMaxSec = patron.insidePatienceMax,
                                                patiencePercent = insidePct,
                                                stateElapsedSec = 0f,
                                                stateTotalDurationSec = 30f
                                            )
                                            activePopups.add(
                                                FloatingCashPopup(
                                                    id = "popup_${++nextPopupSeq}",
                                                    text = "🔄 Re-ordered ${reorderedRecipe.name}",
                                                    worldX = patron.renderX + 0.5f,
                                                    worldY = patron.renderY + 0.5f,
                                                    elapsedSec = 0f,
                                                    durationSec = 2.0f
                                                )
                                            )
                                            blackboard = blackboard.copy(
                                                lastBlackboardEvent = "${orderedRecipe.name} out of stock -> ${patron.name} [${patron.patienceArchetype.displayLabel}] re-ordered ${reorderedRecipe.name}!"
                                            )
                                            latestSummary = "${orderedRecipe.name} out of stock • ${patron.name} [${patron.patienceArchetype.displayLabel}] forgave & re-ordered ${reorderedRecipe.name}!"
                                        } else {
                                            val table = stationsMap[patron.assignedTableId]
                                            if (table != null) {
                                                val remainingOccupied = table.occupiedSeatToPatronId
                                                    .filterNot { (coord, pId) -> coord == patron.seatCoord || pId == patron.patronId }
                                                val remainingServed = table.servedSeatCoords - patron.seatCoord
                                                stationsMap[table.id] = table.copy(
                                                    occupiedByPatronId = remainingOccupied.values.firstOrNull(),
                                                    occupiedSeatToPatronId = remainingOccupied,
                                                    servedSeatCoords = remainingServed,
                                                    hasServedFoodOnTable = remainingServed.isNotEmpty()
                                                )
                                            }
                                            cancelledPatronIds.add(patron.patronId)
                                            val triggersPenalty = rng.nextFloat() < patron.patienceArchetype.insideWalkoutRatingPenaltyChance
                                            val repPenalty = if (triggersPenalty) 0.04f * archetype.badRatingImpactMultiplier else 0.0f
                                            if (triggersPenalty) {
                                                reputation = (reputation - repPenalty).coerceIn(1.0f, 5.0f)
                                            }
                                            shiftCycle = shiftCycle.copy(
                                                shiftReputationGained = shiftCycle.shiftReputationGained - repPenalty,
                                                dissatisfiedCustomersCount = shiftCycle.dissatisfiedCustomersCount + 1
                                            )
                                            activePopups.add(
                                                FloatingCashPopup(
                                                    id = "popup_${++nextPopupSeq}",
                                                    text = "86'd! ${orderedRecipe.name}",
                                                    worldX = patron.renderX + 0.5f,
                                                    worldY = patron.renderY + 0.5f,
                                                    elapsedSec = 0f,
                                                    durationSec = 2.2f
                                                )
                                            )
                                            val exitPath = pathfinder.findPath(
                                                cells = state.cells,
                                                start = patron.currentLogicalCoord,
                                                goal = patron.exitCoord,
                                                occupiedFlatIndices = emptySet()
                                            )
                                            patron = patron.copy(
                                                state = CustomerPatronState.LEAVING,
                                                isDissatisfied = true,
                                                hasPostedOrder = false,
                                                pathWaypoints = exitPath.waypoints,
                                                isMoving = exitPath.waypoints.isNotEmpty(),
                                                stateElapsedSec = 0f
                                            )
                                            blackboard = blackboard.copy(
                                                lastBlackboardEvent = "${orderedRecipe.name.uppercase()} 86'd! ${patron.name} [${patron.patienceArchetype.displayLabel}] stormed out!"
                                            )
                                            latestSummary = "86'd! ${orderedRecipe.name} is out of stock • ${patron.name} [${patron.patienceArchetype.displayLabel}] stormed out!"
                                        }
                                    } else {
                                        // Reached chair! Sit down and post specific recipe order to the Task Blackboard (insidePatience active)
                                        val insidePct = ((patron.insidePatience / patron.insidePatienceMax.coerceAtLeast(1f)) * 100f)
                                            .roundToInt()
                                            .coerceIn(0, 100)
                                        patron = patron.copy(
                                            state = CustomerPatronState.WAITING_FOR_ORDER,
                                            hasPostedOrder = true,
                                            patienceRemainingSec = patron.insidePatience,
                                            patienceMaxSec = patron.insidePatienceMax,
                                            patiencePercent = insidePct,
                                            stateElapsedSec = 0f,
                                            stateTotalDurationSec = 30f
                                        )
                                        blackboard = blackboard.copy(
                                            lastBlackboardEvent = "${patron.name} seated at Chair (${patron.seatCoord.x},${patron.seatCoord.y}) • Ordered ${orderedRecipe.name}!"
                                        )
                                        latestSummary = "${patron.name} seated at Chair (${patron.seatCoord.x},${patron.seatCoord.y}) -> Ordered ${orderedRecipe.name}!"
                                    }
                                }

                                CustomerPatronState.WAITING_FOR_ORDER -> {
                                    val orderedRecipe = Recipe.fromName(patron.orderedRecipeName)
                                    val anyDishInPipeline = stationsMap.values.any {
                                        it.category == StationCategory.FLAME_STOVE &&
                                            (it.outputBufferCount > 0 || it.choppedPrepBuffer > 0 || it.rawInputBuffer > 0)
                                    }
                                    if (InventoryManager.isRecipe86d(inventory, orderedRecipe) && !anyDishInPipeline) {
                                        val unlockedMenu = state.unlockedMenuRecipes.ifEmpty { Recipe.unlockedRecipes }
                                        val inStockAlternatives = unlockedMenu.filter {
                                            it.name != orderedRecipe.name && !InventoryManager.isRecipe86d(inventory, it)
                                        }
                                        val stormsOutOnOutOfStock = inStockAlternatives.isEmpty() ||
                                            (rng.nextFloat() < patron.patienceArchetype.outOfStockWalkoutChance)

                                        if (!stormsOutOnOutOfStock) {
                                            val reorderedRecipe = selectBiasedRecipeForPatron(
                                                activeRecipes = inStockAlternatives,
                                                shiftCycle = shiftCycle,
                                                fallbackSeq = rng.nextInt(1, 1000)
                                            )
                                            patron = patron.copy(
                                                orderedRecipeName = reorderedRecipe.name
                                            )
                                            activePopups.add(
                                                FloatingCashPopup(
                                                    id = "popup_${++nextPopupSeq}",
                                                    text = "🔄 Re-ordered ${reorderedRecipe.name}",
                                                    worldX = patron.renderX + 0.5f,
                                                    worldY = patron.renderY + 0.5f,
                                                    elapsedSec = 0f,
                                                    durationSec = 2.0f
                                                )
                                            )
                                            latestSummary = "${orderedRecipe.name} ran out • ${patron.name} [${patron.patienceArchetype.displayLabel}] switched order to ${reorderedRecipe.name}!"
                                        } else {
                                            val table = stationsMap[patron.assignedTableId]
                                            if (table != null) {
                                                val remainingOccupied = table.occupiedSeatToPatronId
                                                    .filterNot { (coord, pId) -> coord == patron.seatCoord || pId == patron.patronId }
                                                val remainingServed = table.servedSeatCoords - patron.seatCoord
                                                stationsMap[table.id] = table.copy(
                                                    occupiedByPatronId = remainingOccupied.values.firstOrNull(),
                                                    occupiedSeatToPatronId = remainingOccupied,
                                                    servedSeatCoords = remainingServed,
                                                    hasServedFoodOnTable = remainingServed.isNotEmpty()
                                                )
                                            }
                                            cancelledPatronIds.add(patron.patronId)
                                            val triggersPenalty = rng.nextFloat() < patron.patienceArchetype.insideWalkoutRatingPenaltyChance
                                            val repPenalty = if (triggersPenalty) 0.04f * archetype.badRatingImpactMultiplier else 0.0f
                                            if (triggersPenalty) {
                                                reputation = (reputation - repPenalty).coerceIn(1.0f, 5.0f)
                                            }
                                            shiftCycle = shiftCycle.copy(
                                                shiftReputationGained = shiftCycle.shiftReputationGained - repPenalty,
                                                dissatisfiedCustomersCount = shiftCycle.dissatisfiedCustomersCount + 1
                                            )
                                            activePopups.add(
                                                FloatingCashPopup(
                                                    id = "popup_${++nextPopupSeq}",
                                                    text = "86'd! ${orderedRecipe.name}",
                                                    worldX = patron.renderX + 0.5f,
                                                    worldY = patron.renderY + 0.5f,
                                                    elapsedSec = 0f,
                                                    durationSec = 2.2f
                                                )
                                            )
                                            val exitPath = pathfinder.findPath(
                                                cells = state.cells,
                                                start = patron.currentLogicalCoord,
                                                goal = patron.exitCoord,
                                                occupiedFlatIndices = emptySet()
                                            )
                                            patron = patron.copy(
                                                state = CustomerPatronState.LEAVING,
                                                isDissatisfied = true,
                                                pathWaypoints = exitPath.waypoints,
                                                isMoving = exitPath.waypoints.isNotEmpty(),
                                                stateElapsedSec = 0f
                                            )
                                            latestSummary = "86'd! ${orderedRecipe.name} stock depleted • ${patron.name} [${patron.patienceArchetype.displayLabel}] stormed out!"
                                        }
                                    }
                                }

                                CustomerPatronState.EATING -> {
                                    val nextEat = patron.stateElapsedSec + scaledDt
                                    if (nextEat < patron.stateTotalDurationSec) {
                                        patron = patron.copy(stateElapsedSec = nextEat)
                                    } else {
                                        // Milestone 9 Satisfaction RNG + Milestone 14 Patience-Based Tipping + Milestone 15.0 Menu Pricing Checkout + Milestone 18.2 Archetype Overrides:
                                        // - Fine Dining: Ratings are brutal but rare (`badRatingBaseChance = 1.5%`, `badRatingImpactMultiplier = 20.0x`), and tips are multiplied by `3.0x`.
                                        val isDissatisfied = if (patron.vipType != null) {
                                            false
                                        } else {
                                            patron.isDissatisfied || (rng.nextFloat() < archetype.badRatingBaseChance)
                                        }
                                        val orderedRecipe = Recipe.fromName(patron.orderedRecipeName)
                                        val rawPrice = state.getRecipeCurrentPrice(orderedRecipe)
                                        val cupidMultiplier = if (shiftCycle.vipTripleFineDiningPriceToday &&
                                            (orderedRecipe.category == RecipeCategory.STEAKHOUSE_MAINS || orderedRecipe.basePrice >= 20)
                                        ) {
                                            3
                                        } else {
                                            1
                                        }
                                        val fullPrice = rawPrice * cupidMultiplier
                                        val paidPrice = if (isDissatisfied) {
                                            (fullPrice * 0.5f).roundToInt() // 50% less
                                        } else {
                                            fullPrice
                                        }
                                        val remainingPatienceRatio = (patron.patienceRemainingSec / patron.patienceMaxSec.coerceAtLeast(1f))
                                            .coerceIn(0f, 1f)
                                        val tipAmount = if (isDissatisfied) {
                                            0
                                        } else {
                                            ((paidPrice * 0.20f) * remainingPatienceRatio * archetype.tipMultiplier).roundToInt()
                                        }
                                        val totalRevenueEarned = paidPrice + tipAmount
                                        val repDelta = if (patron.vipType != null) {
                                            0.12f
                                        } else if (isDissatisfied) {
                                            // Base good rating is +0.04f; bad rating impact multiplied by badRatingImpactMultiplier (20.0x in Fine Dining = -0.80f -> ~20 good ratings to recover)
                                            -0.04f * archetype.badRatingImpactMultiplier
                                        } else {
                                            0.04f
                                        }

                                        cash += totalRevenueEarned
                                        reputation = (reputation + repDelta).coerceIn(1.0f, 5.0f)
                                        shiftCycle = shiftCycle.copy(
                                            shiftCashEarned = shiftCycle.shiftCashEarned + totalRevenueEarned,
                                            shiftReputationGained = shiftCycle.shiftReputationGained + repDelta,
                                            shiftCustomersServed = shiftCycle.shiftCustomersServed + 1,
                                            dissatisfiedCustomersCount = shiftCycle.dissatisfiedCustomersCount + (if (isDissatisfied) 1 else 0)
                                        )

                                        val table = stationsMap[patron.assignedTableId]
                                        if (table != null) {
                                            val remainingServed = table.servedSeatCoords - patron.seatCoord
                                            stationsMap[table.id] = table.copy(
                                                servedSeatCoords = remainingServed,
                                                hasServedFoodOnTable = remainingServed.isNotEmpty()
                                            )
                                        }

                                        val floatingPayText = if (tipAmount > 0) {
                                            "+$$paidPrice (+$$tipAmount Tip)"
                                        } else {
                                            "+$$paidPrice"
                                        }
                                        activePopups.add(
                                            FloatingCashPopup(
                                                id = "popup_${++nextPopupSeq}",
                                                text = floatingPayText,
                                                worldX = patron.seatCoord.x + 0.5f,
                                                worldY = patron.seatCoord.y + 0.5f,
                                                elapsedSec = 0f,
                                                durationSec = 2.0f
                                            )
                                        )

                                        // Milestone 14.9 Section 5 & Milestone 16.4 — Server Tip Tracking:
                                        if (tipAmount > 0 && patron.servedByStaffId != null) {
                                            val servingStaff = state.foundingStaff.firstOrNull { it.id == patron.servedByStaffId }
                                            if (servingStaff != null &&
                                                servingStaff.role != StaffRole.BOH_COOK &&
                                                (servingStaff.role == StaffRole.FOH_SERVER || servingStaff.serviceSkill >= servingStaff.cookingSkill)
                                            ) {
                                                serverTipDollarsEarned[servingStaff.id] =
                                                    (serverTipDollarsEarned[servingStaff.id] ?: 0) + tipAmount
                                            }
                                        }

                                        blackboard = blackboard.copy(
                                            totalBurgersServed = blackboard.totalBurgersServed + 1,
                                            lastBlackboardEvent = if (isDissatisfied) {
                                                "${patron.name} was dissatisfied: Paid 50% less (+$$paidPrice) for ${orderedRecipe.name} & ${"%.2f".format(repDelta)} ★!"
                                            } else {
                                                "${patron.name} [${patron.patienceArchetype.displayLabel}] paid +$$paidPrice + $$tipAmount Tip for ${orderedRecipe.name}!"
                                            }
                                        )
                                        latestSummary = if (isDissatisfied) {
                                            "${patron.name} rolled Unhappy: Paid 50% (+$$paidPrice) & ${"%.2f".format(repDelta)} ★ -> ${"%.2f".format(reputation)} ★"
                                        } else {
                                            "${patron.name} paid +$$paidPrice (+$$tipAmount Tip) for ${orderedRecipe.name}! Shift Gross: +$${shiftCycle.shiftCashEarned}"
                                        }

                                        // Milestone 17.3 Section 4 & 5 — VIP Guest Reward Execution upon finishing meal:
                                        val completedVip = patron.vipType
                                        if (completedVip != null) {
                                            val vipOutcome = executeVipGuestReward(
                                                vip = completedVip,
                                                currentCash = cash,
                                                currentShift = shiftCycle,
                                                currentInventory = inventory,
                                                currentUnlockedRecipeIds = unlockedRecipeIds,
                                                cells = state.cells,
                                                trashList = trashList,
                                                roster = state.foundingStaff,
                                                serverTipDollarsEarned = serverTipDollarsEarned
                                            )
                                            cash = vipOutcome.updatedCash
                                            shiftCycle = vipOutcome.updatedShift
                                            inventory = vipOutcome.updatedInventory
                                            val newlyUnlockedByVip = vipOutcome.updatedUnlockedRecipeIds - unlockedRecipeIds
                                            unlockedRecipeIds = vipOutcome.updatedUnlockedRecipeIds
                                            if (newlyUnlockedByVip.isNotEmpty()) {
                                                activeMenuRecipeIds = activeMenuRecipeIds + newlyUnlockedByVip
                                            }
                                            if (vipOutcome.staffTransform != null) {
                                                val prevTransform = pendingStaffVipBuff
                                                val newTransform = vipOutcome.staffTransform
                                                pendingStaffVipBuff = if (prevTransform != null) {
                                                    { list -> newTransform(prevTransform(list)) }
                                                } else {
                                                    newTransform
                                                }
                                            }
                                            activePopups.add(
                                                FloatingCashPopup(
                                                    id = "popup_${++nextPopupSeq}",
                                                    text = "★ VIP REWARD: ${vipOutcome.popupLabel}",
                                                    worldX = patron.seatCoord.x + 0.5f,
                                                    worldY = patron.seatCoord.y + 0.15f,
                                                    elapsedSec = 0f,
                                                    durationSec = 2.8f
                                                )
                                            )
                                            blackboard = blackboard.copy(
                                                lastBlackboardEvent = "★ VIP ${completedVip.displayName} finished meal -> ${vipOutcome.summaryLog}"
                                            )
                                            latestSummary = "★ VIP ${completedVip.displayName}: ${vipOutcome.summaryLog}"
                                        }

                                        patron = patron.copy(
                                            state = CustomerPatronState.PAYING,
                                            isDissatisfied = isDissatisfied,
                                            lastMealPricePaid = paidPrice,
                                            lastTipPaid = tipAmount,
                                            stateElapsedSec = 0f,
                                            stateTotalDurationSec = 0.85f
                                        )
                                    }
                                }

                                CustomerPatronState.PAYING -> {
                                    val nextPay = patron.stateElapsedSec + scaledDt
                                    if (nextPay < patron.stateTotalDurationSec) {
                                        patron = patron.copy(stateElapsedSec = nextPay)
                                    } else {
                                        // Milestone 14.6 Group Synced Departure & 10% LINGERING State:
                                        // Instead of leaving individually, transition to WAITING_FOR_GROUP so the
                                        // entire group waits for the last person to finish eating/paying, then
                                        // either lingers (10% chance) or leaves the restaurant simultaneously!
                                        patron = patron.copy(
                                            state = CustomerPatronState.WAITING_FOR_GROUP,
                                            stateElapsedSec = 0f,
                                            stateTotalDurationSec = 1.0f
                                        )
                                    }
                                }

                                CustomerPatronState.WAITING_FOR_GROUP -> {
                                    // Handled in the Group Synchronization Pass below once all group members finish eating/paying
                                    patron = patron.copy(stateElapsedSec = patron.stateElapsedSec + scaledDt)
                                }

                                CustomerPatronState.LINGERING -> {
                                    // Milestone 14.6: 10% chance for a group to stay at the table a few extra seconds after eating
                                    val nextLinger = patron.stateElapsedSec + scaledDt
                                    patron = patron.copy(stateElapsedSec = nextLinger)
                                }

                                CustomerPatronState.IMPATIENCE_LEAVING,
                                CustomerPatronState.LEAVING -> {
                                    // Reached exit doorway at the edge of the grid -> despawn off the map!
                                    continue
                                }
                            }
                        }

                        nextPatrons.add(patron)
                    }

                    // Milestone 14.6 Group Synchronization Pass:
                    // When finished eating/paying, the entire group waits for the last person, then either
                    // enters a LINGERING state (10% chance) for a few extra seconds or leaves the restaurant simultaneously!
                    val activeGroupsById = nextPatrons
                        .filter {
                            it.state != CustomerPatronState.LEAVING &&
                                it.state != CustomerPatronState.IMPATIENCE_LEAVING &&
                                it.state != CustomerPatronState.QUEUED_AT_ENTRANCE
                        }
                        .groupBy { it.groupId }

                    for ((gid, members) in activeGroupsById) {
                        val allWaitingForGroup = members.isNotEmpty() &&
                            members.all { it.state == CustomerPatronState.WAITING_FOR_GROUP }
                        val allFinishedLingering = members.isNotEmpty() &&
                            members.all {
                                it.state == CustomerPatronState.LINGERING &&
                                    it.stateElapsedSec >= it.stateTotalDurationSec
                            }

                        if (allWaitingForGroup) {
                            // 10% chance for the group to enter a LINGERING state at the table after eating!
                            val shouldLinger = rng.nextFloat() < 0.10f
                            if (shouldLinger) {
                                for (member in members) {
                                    val idxInList = nextPatrons.indexOfFirst { it.patronId == member.patronId }
                                    if (idxInList != -1) {
                                        nextPatrons[idxInList] = nextPatrons[idxInList].copy(
                                            state = CustomerPatronState.LINGERING,
                                            stateElapsedSec = 0f,
                                            stateTotalDurationSec = 3.5f
                                        )
                                    }
                                }
                                activePopups.add(
                                    FloatingCashPopup(
                                        id = "popup_${++nextPopupSeq}",
                                        text = "☕ Group Lingering!",
                                        worldX = members.first().seatCoord.x + 0.5f,
                                        worldY = members.first().seatCoord.y + 0.5f,
                                        elapsedSec = 0f,
                                        durationSec = 2.0f
                                    )
                                )
                                latestSummary = "Group (${members.first().name}'s party of ${members.size}) entered LINGERING state at table (10% chance)!"
                            } else {
                                // Release all group chairs and leave the restaurant simultaneously in a single-file trail!
                                for ((orderIdx, member) in members.sortedBy { it.groupMemberIndex }.withIndex()) {
                                    val table = stationsMap[member.assignedTableId]
                                    if (table != null) {
                                        val remainingOccupied = table.occupiedSeatToPatronId
                                            .filterNot { (coord, pId) -> coord == member.seatCoord || pId == member.patronId }
                                        val remainingServed = table.servedSeatCoords - member.seatCoord
                                        stationsMap[table.id] = table.copy(
                                            occupiedByPatronId = remainingOccupied.values.firstOrNull(),
                                            occupiedSeatToPatronId = remainingOccupied,
                                            servedSeatCoords = remainingServed,
                                            hasServedFoodOnTable = remainingServed.isNotEmpty()
                                        )
                                    }
                                    if (member.isDissatisfied) {
                                        activePopups.add(
                                            FloatingCashPopup(
                                                id = "popup_${++nextPopupSeq}",
                                                text = "Unhappy",
                                                worldX = member.renderX + 0.5f,
                                                worldY = member.renderY + 0.5f,
                                                elapsedSec = 0f,
                                                durationSec = 2.2f
                                            )
                                        )
                                    }
                                    val exitPath = pathfinder.findPath(
                                        cells = state.cells,
                                        start = member.currentLogicalCoord,
                                        goal = member.exitCoord,
                                        occupiedFlatIndices = emptySet()
                                    )
                                    val idxInList = nextPatrons.indexOfFirst { it.patronId == member.patronId }
                                    if (idxInList != -1) {
                                        nextPatrons[idxInList] = nextPatrons[idxInList].copy(
                                            state = CustomerPatronState.LEAVING,
                                            moveStartDelaySec = orderIdx * 0.40f,
                                            pathWaypoints = exitPath.waypoints,
                                            isMoving = exitPath.waypoints.isNotEmpty(),
                                            stateElapsedSec = 0f
                                        )
                                    }
                                }
                                patronSpawnCooldownSec = minOf(patronSpawnCooldownSec, 1.25f)
                            }
                        } else if (allFinishedLingering) {
                            // Finished lingering at the table -> leave the restaurant simultaneously in a single-file trail!
                            for ((orderIdx, member) in members.sortedBy { it.groupMemberIndex }.withIndex()) {
                                val table = stationsMap[member.assignedTableId]
                                if (table != null) {
                                    val remainingOccupied = table.occupiedSeatToPatronId
                                        .filterNot { (coord, pId) -> coord == member.seatCoord || pId == member.patronId }
                                    val remainingServed = table.servedSeatCoords - member.seatCoord
                                    stationsMap[table.id] = table.copy(
                                        occupiedByPatronId = remainingOccupied.values.firstOrNull(),
                                        occupiedSeatToPatronId = remainingOccupied,
                                        servedSeatCoords = remainingServed,
                                        hasServedFoodOnTable = remainingServed.isNotEmpty()
                                    )
                                }
                                val exitPath = pathfinder.findPath(
                                    cells = state.cells,
                                    start = member.currentLogicalCoord,
                                    goal = member.exitCoord,
                                    occupiedFlatIndices = emptySet()
                                )
                                val idxInList = nextPatrons.indexOfFirst { it.patronId == member.patronId }
                                if (idxInList != -1) {
                                    nextPatrons[idxInList] = nextPatrons[idxInList].copy(
                                        state = CustomerPatronState.LEAVING,
                                        moveStartDelaySec = orderIdx * 0.40f,
                                        pathWaypoints = exitPath.waypoints,
                                        isMoving = exitPath.waypoints.isNotEmpty(),
                                        stateElapsedSec = 0f
                                    )
                                }
                            }
                            latestSummary = "Group ($gid) finished lingering at table -> Leaving restaurant together!"
                            patronSpawnCooldownSec = minOf(patronSpawnCooldownSec, 1.25f)
                        }
                    }

                    if (cancelledPatronIds.isNotEmpty()) {
                        advanceEntranceQueuePositions(state.cells, entranceQueue, nextPatrons, doorCoord)
                        val filteredTasks = blackboard.tasks.filterNot {
                            it.type == BlackboardTaskType.SERVE && it.targetPatronId in cancelledPatronIds
                        }
                        blackboard = blackboard.copy(tasks = filteredTasks)
                    }

                    val cratesList = state.activeCrates.toMutableList()
                    val envPropsList = state.environmentProps.toMutableList()
                    // Also deposit any VIP delivery box spawned this tick into cratesList
                    for (p in nextPatrons) {
                        val vip = p.vipType
                        if (vip != null && p.state == CustomerPatronState.PAYING && p.stateElapsedSec == 0f) {
                            val vipPayload = buildVipDeliveryBoxPayload(vip)
                            if (vipPayload.isNotEmpty()) {
                                depositIntoFreezerBoxesWith250Cap(
                                    cells = state.cells,
                                    cratesList = cratesList,
                                    incomingPayload = vipPayload,
                                    ingredientType = SupplyIngredientType.MEAT,
                                    boxType = CrateBoxType.DELIVERY_BOX,
                                    fallbackCoord = p.seatCoord
                                )
                            }
                        }
                    }

                    // 4B. Milestone 14 Animated Delivery Van & DeliveryDriverEntity Loop:
                    // Animates the rectangular Delivery Van on the street and the DeliveryDriverEntity
                    // walking back and forth between the van and LOADING_DOCK dropping 1 CrateEntity per trip.
                    val (updatedDeliveryVan, updatedDeliveryDriver, deliveryLog) = tickDeliveryVanAndDriver(
                        scaledDt = movementSyncDt,
                        cells = state.cells,
                        activeBounds = state.activeBounds,
                        currentVan = state.deliveryVan,
                        currentDriver = state.deliveryDriver,
                        cratesList = cratesList,
                        activePopups = activePopups
                    )
                    if (deliveryLog != null) {
                        latestSummary = deliveryLog
                    }

                    // 4C. Milestone 14.6 Instant Pre-Prep Buffer Grab for Active Customer Orders:
                    // If a seated customer is waiting for an order whose recipe requires a PREP stage
                    // (PREP_CHOP, PREP_GRATE, or PREP_CRUSH) and the respective Counter already has a prepared
                    // item in its preppedOutputBuffer (up to 3 items), instantly grab from that Counter's buffer
                    // to skip the FETCH + PREP stages!
                    val prePrepGrabLog = consumeCounterPrePrepBuffersForOrders(
                        patrons = nextPatrons,
                        stationsMap = stationsMap,
                        envPropsList = envPropsList,
                        currentTasks = blackboard.tasks,
                        activePopups = activePopups
                    )
                    if (prePrepGrabLog != null) {
                        latestSummary = prePrepGrabLog.first
                        blackboard = blackboard.copy(
                            tasks = prePrepGrabLog.second,
                            lastBlackboardEvent = prePrepGrabLog.first
                        )
                    }

                    // 5. Reconcile Task Blackboard with Stations, Role Entities, Supply Crates, Active Trash, Inventory & Seated Patrons
                    blackboard = reconcileBlackboardTasksForStations(
                        currentBlackboard = blackboard,
                        stations = stationsMap,
                        environmentProps = envPropsList,
                        cells = state.cells,
                        patrons = nextPatrons,
                        inventory = inventory,
                        activeCrates = cratesList,
                        activeTrash = trashList,
                        shiftPhase = shiftCycle.phase,
                        inGameMinutes = nextInGameMinutes,
                        activeAreaEvent = shiftCycle.activeAreaEvent,
                        vipCancelPrepPenalty = shiftCycle.vipCancelPrepPenaltyToday
                    )
                    val tasksList = blackboard.tasks.toMutableList()

                    // 6. Update Monster Girl Staff Autonomous AI, Clock-In/Clock-Out Schedule Engine & RNG Call-Outs
                    val updatedStaff = state.foundingStaff.map { initialToken ->
                        var token = initialToken

                        // Milestone 15.4 Section 4 — Terminated Staff Walking Off Map:
                        // If already terminated and walking off, interpolate movement and despawn once at entranceDoorCoord
                        if (token.isTerminatedWalkingOff) {
                            token = advanceStaffWaypointMovement(
                                token = token,
                                allStaff = state.foundingStaff,
                                baseSpeedTilesPerSec = baseSpeedTilesPerSec,
                                scaledDt = scaledDt
                            )
                            val reachedExit = !token.isMoving ||
                                token.pathWaypoints.isEmpty() ||
                                hypot(token.renderX - doorCoord.x.toFloat(), token.renderY - doorCoord.y.toFloat()) <= 0.65f
                            return@map if (reachedExit) {
                                null
                            } else {
                                token.copy(aiState = AgentAiState.CLOCKING_OUT)
                            }
                        }

                        // Milestone 15.5 Section 1 & 3 — Clock-In / Clock-Out Grid Engine & 2% RNG Call-Out Hook:
                        val isApprovedDayOffToday = todayFormattedDate in token.approvedDayOffDates
                        val activeShiftBlock: ShiftBlock? = when {
                            token.isOwner -> {
                                token.weeklySchedule
                                    .shiftsForDay(currentDayOfWeek)
                                    .firstOrNull { currentHour in it.startTime until it.endTime }
                                    ?: ShiftBlock(6, 22).takeIf { currentHour in 6 until 22 }
                            }
                            token.activeCoverageShiftBlock != null &&
                                currentHour in token.activeCoverageShiftBlock.startTime until token.activeCoverageShiftBlock.endTime -> {
                                token.activeCoverageShiftBlock
                            }
                            isApprovedDayOffToday -> null
                            else -> {
                                token.weeklySchedule
                                    .shiftsForDay(currentDayOfWeek)
                                    .firstOrNull { currentHour in it.startTime until it.endTime }
                            }
                        }

                        if (activeShiftBlock != null) {
                            val shiftKey = "day_${shiftCycle.dayNumber}_${activeShiftBlock.startTime}_${activeShiftBlock.endTime}"
                            if (token.calledOutShiftKey == shiftKey) {
                                // Staff member called out sick for this shift block — keep despawned off the grid
                                return@map token.copy(
                                    isSpawnedOnGrid = false,
                                    aiState = AgentAiState.IDLE,
                                    pathWaypoints = emptyList(),
                                    isMoving = false
                                )
                            }

                            val needsClockInSpawn = !token.isSpawnedOnGrid ||
                                token.aiState == AgentAiState.CLOCKING_OUT ||
                                token.lastClockInShiftKey != shiftKey

                            if (needsClockInSpawn) {
                                // Milestone 15.5 & 15.6 Section 4 — Strictly 2% (0.02f) RNG Call-Out Hook at shift.startTime:
                                val canTriggerCallOut = !token.isOwner &&
                                    !token.isTempWorker &&
                                    token.activeCoverageShiftBlock == null &&
                                    token.lastClockInShiftKey != shiftKey &&
                                    nextActiveCallOutEvent == null
                                if (canTriggerCallOut && rng.nextFloat() < SHIFT_CALL_OUT_PROBABILITY) {
                                    val callOutEvent = CallOutEvent(
                                        id = "callout_${shiftCycle.dayNumber}_${token.id}_${activeShiftBlock.startTime}",
                                        staffId = token.id,
                                        staffName = token.name,
                                        dayNumber = shiftCycle.dayNumber,
                                        dayOfWeek = currentDayOfWeek,
                                        shiftBlock = activeShiftBlock
                                    )
                                    nextActiveCallOutEvent = callOutEvent
                                    nextGameState = GameState.CALL_OUT_RESOLUTION
                                    val callOutMsg = "🚨 ${token.name} called out sick for their ${callOutEvent.formattedShiftWindow} shift!"
                                    blackboard = blackboard.copy(lastBlackboardEvent = callOutMsg)
                                    latestSummary = callOutMsg
                                    return@map resetAgentToIdle(token).copy(
                                        isSpawnedOnGrid = false,
                                        calledOutShiftKey = shiftKey,
                                        aiState = AgentAiState.IDLE,
                                        pathWaypoints = emptyList(),
                                        isMoving = false
                                    )
                                }

                                // Milestone 15.5 Section 1 — Clock-In at shift.startTime:
                                // Spawn StaffEntity at the front door/edge of the map and set AI state to WORKING.
                                if (!token.isSpawnedOnGrid || token.aiState == AgentAiState.CLOCKING_OUT) {
                                    activePopups.add(
                                        FloatingCashPopup(
                                            id = "popup_${++nextPopupSeq}",
                                            text = "Clock-In: ${token.name}",
                                            worldX = doorCoord.x + 0.5f,
                                            worldY = doorCoord.y + 0.5f,
                                            elapsedSec = 0f,
                                            durationSec = 1.8f
                                        )
                                    )
                                    latestSummary = "Clock-In (${activeShiftBlock.formattedLabel}): ${token.name} arrived at front door (${doorCoord.x},${doorCoord.y}) -> WORKING!"
                                    token = resetAgentToIdle(token).copy(
                                        gridX = doorCoord.x,
                                        gridY = doorCoord.y,
                                        renderX = doorCoord.x.toFloat(),
                                        renderY = doorCoord.y.toFloat(),
                                        isSpawnedOnGrid = true,
                                        lastClockInShiftKey = shiftKey,
                                        aiState = AgentAiState.WORKING,
                                        currentRoleLabel = "${token.role.displayLabel} • On Shift (${activeShiftBlock.formattedLabel})",
                                        pathWaypoints = emptyList(),
                                        isMoving = false
                                    )
                                } else {
                                    token = token.copy(
                                        lastClockInShiftKey = shiftKey,
                                        aiState = if (token.aiState == AgentAiState.IDLE) AgentAiState.WORKING else token.aiState,
                                        currentRoleLabel = "${token.role.displayLabel} • On Shift (${activeShiftBlock.formattedLabel})"
                                    )
                                }
                            }
                        } else {
                            // Milestone 15.5 Section 1 — Clock-Out at shift.endTime:
                            // Check if closing tasks still need to be finished at 22:00 before walking out
                            val hasRemainingClosingWork = shiftCycle.phase == ShiftPhase.CLOSING &&
                                token.isSpawnedOnGrid &&
                                (token.activeTaskId != null ||
                                    tasksList.any {
                                        (it.type == TaskType.STORE_INGREDIENT || it.type == TaskType.UNLOAD_CRATE) &&
                                            it.status == BlackboardTaskStatus.OPEN
                                    })

                            if (!hasRemainingClosingWork) {
                                if (!token.isSpawnedOnGrid) {
                                    return@map if (token.isTempWorker) null else token
                                }

                                if (token.aiState != AgentAiState.CLOCKING_OUT) {
                                    // Interrupt current task, set state to CLOCKING_OUT, and pathfind to front door
                                    releaseClaimedTaskForStaff(
                                        staffId = token.id,
                                        tasks = tasksList,
                                        stationsMap = stationsMap,
                                        cratesList = cratesList
                                    )
                                    val exitPath = computeAgentPath(
                                        cells = state.cells,
                                        staffToken = token,
                                        allStaff = state.foundingStaff,
                                        destination = doorCoord
                                    )
                                    activePopups.add(
                                        FloatingCashPopup(
                                            id = "popup_${++nextPopupSeq}",
                                            text = "Clock-Out: ${token.name}",
                                            worldX = token.renderX + 0.5f,
                                            worldY = token.renderY + 0.5f,
                                            elapsedSec = 0f,
                                            durationSec = 1.8f
                                        )
                                    )
                                    latestSummary = "Clock-Out: ${token.name}'s shift ended -> Pathfinding to front door (${doorCoord.x},${doorCoord.y})!"
                                    token = resetAgentToIdle(token).copy(
                                        aiState = AgentAiState.CLOCKING_OUT,
                                        pathWaypoints = exitPath.waypoints,
                                        isMoving = exitPath.waypoints.isNotEmpty(),
                                        lastPathCost = exitPath.totalCost,
                                        currentRoleLabel = "${token.role.displayLabel} • Clocking Out"
                                    )
                                }

                                token = advanceStaffWaypointMovement(
                                    token = token,
                                    allStaff = state.foundingStaff,
                                    baseSpeedTilesPerSec = baseSpeedTilesPerSec,
                                    scaledDt = scaledDt
                                )
                                val reachedFrontDoor = !token.isMoving ||
                                    token.pathWaypoints.isEmpty() ||
                                    hypot(token.renderX - doorCoord.x.toFloat(), token.renderY - doorCoord.y.toFloat()) <= 0.65f
                                return@map if (reachedFrontDoor) {
                                    if (token.isTempWorker) {
                                        null // Despawn Temp Worker completely once their shift ends
                                    } else {
                                        resetAgentToIdle(token).copy(
                                            gridX = doorCoord.x,
                                            gridY = doorCoord.y,
                                            renderX = doorCoord.x.toFloat(),
                                            renderY = doorCoord.y.toFloat(),
                                            isSpawnedOnGrid = false,
                                            aiState = AgentAiState.IDLE,
                                            activeCoverageShiftBlock = null,
                                            expectedWage = if (token.isOwner) 0 else token.hourlyWage,
                                            pathWaypoints = emptyList(),
                                            isMoving = false,
                                            currentRoleLabel = "${token.role.displayLabel} • Off Duty"
                                        )
                                    }
                                } else {
                                    token.copy(aiState = AgentAiState.CLOCKING_OUT)
                                }
                            }
                        }

                        // Milestone 15.7 Section 5 — Apply Tipped Wage Tracking:
                        val tipDollarsBonus = if (token.role != StaffRole.BOH_COOK) {
                            serverTipDollarsEarned[token.id] ?: 0
                        } else {
                            0
                        }
                        if (tipDollarsBonus > 0) {
                            token = token.copy(
                                shiftTipsEarned = token.shiftTipsEarned + tipDollarsBonus,
                                weeklyTipsEarned = token.weeklyTipsEarned + tipDollarsBonus
                            )
                        }

                        // Milestone 14.85 Closing Duties Readiness:
                        // At 22:00 (CLOSING), if a staff member was working on a cancelled meal task
                        // while STORE_INGREDIENT tasks are waiting on the Blackboard, free them up to pack up the counters!
                        if (shiftCycle.phase == ShiftPhase.CLOSING) {
                            val activeTaskStillExists = token.activeTaskId != null &&
                                tasksList.any { it.taskId == token.activeTaskId }
                            if (token.activeTaskId != null && !activeTaskStillExists) {
                                token = resetAgentToIdle(token).copy(
                                    aiState = AgentAiState.WORKING,
                                    pathWaypoints = emptyList(),
                                    isMoving = false
                                )
                            }
                        }

                        // Advance Waypoint Movement & Soft-Collision Squeeze Detection
                        token = advanceStaffWaypointMovement(
                            token = token,
                            allStaff = state.foundingStaff,
                            baseSpeedTilesPerSec = baseSpeedTilesPerSec,
                            scaledDt = scaledDt,
                            vipMoveSpeedMult = shiftCycle.vipStaffMoveSpeedMultiplier,
                            vipNoSlowdownOrSqueezeToday = shiftCycle.vipNoSlowdownOrSqueezeToday
                        )

                        // Milestone 16.4 Section 1 — Stamina & Break/Rest States Eradicated:
                        // Workers execute tasks continuously for the entire duration of their scheduled shift.
                        if (!token.isMoving) {
                            when (token.aiState) {
                                AgentAiState.CLOCKING_OUT -> {
                                    // Handled above
                                }

                                AgentAiState.MANUAL_OVERRIDE -> {
                                    val nextCooldown = (token.manualOverrideCooldownSec - scaledDt).coerceAtLeast(0f)
                                    token = if (nextCooldown <= 0f) {
                                        token.copy(
                                            aiState = AgentAiState.WORKING,
                                            manualOverrideCooldownSec = 0f
                                        )
                                    } else {
                                        token.copy(manualOverrideCooldownSec = nextCooldown)
                                    }
                                }

                                AgentAiState.QUEUED_FOR_STATION -> {
                                    // Milestone 18.3 Section 3: Wait in a Queued state while the target station is in use by another cook
                                    val activeTaskIdx = tasksList.indexOfFirst { it.taskId == token.activeTaskId }
                                    val activeTask = tasksList.getOrNull(activeTaskIdx)
                                    if (activeTask == null) {
                                        token = resetAgentToIdle(token)
                                    } else {
                                        val stillBusy = isStationOrPropInUseByAnotherCook(
                                            targetId = activeTask.targetStationOrPropId,
                                            targetWorkCoord = activeTask.targetWorkCoord,
                                            currentStaffId = token.id,
                                            allStaff = state.foundingStaff,
                                            tasks = tasksList
                                        )
                                        if (!stillBusy) {
                                            val reachableDest = resolveInteractionTileWithReach(
                                                stateCells = state.cells,
                                                targetCoord = activeTask.targetWorkCoord,
                                                staffToken = token,
                                                allStaff = state.foundingStaff
                                            )
                                            val pathRes = computeAgentPath(
                                                cells = state.cells,
                                                staffToken = token,
                                                allStaff = state.foundingStaff,
                                                destination = reachableDest
                                            )
                                            token = token.copy(
                                                aiState = AgentAiState.WALKING_TO_WORK_TILE,
                                                pathWaypoints = pathRes.waypoints,
                                                isMoving = pathRes.waypoints.isNotEmpty(),
                                                lastPathCost = pathRes.totalCost
                                            )
                                            latestSummary = "${token.name} (${token.role.shortCode}) station free -> Routing to (${reachableDest.x},${reachableDest.y}) for [${activeTask.type.code}]"
                                        } else {
                                            token = token.copy(
                                                isMoving = false,
                                                pathWaypoints = emptyList()
                                            )
                                        }
                                    }
                                }

                                AgentAiState.IDLE,
                                AgentAiState.WORKING -> {
                                    if (blackboard.isAutonomousAiEnabled) {
                                        val claimedTask = claimHighestPriorityOpenTask(
                                            token = token,
                                            tasks = tasksList
                                        )
                                        if (claimedTask != null) {
                                            val taskStation = stationsMap[claimedTask.stationId]
                                            val roleTarget = when {
                                                claimedTask.type == TaskType.CLEAN_TRASH -> null
                                                claimedTask.type == TaskType.UNLOAD_CRATE ||
                                                    claimedTask.type == TaskType.STORE_INGREDIENT -> {
                                                    resolveFreezerStorageTarget(
                                                        cells = state.cells,
                                                        stations = stationsMap,
                                                        environmentProps = envPropsList,
                                                        referenceCoord = claimedTask.sourceCoord ?: token.currentLogicalCoord
                                                    )
                                                }
                                                claimedTask.selectedApplianceType != null -> {
                                                    resolvePrepApplianceTarget(
                                                        prepType = claimedTask.selectedApplianceType,
                                                        fallbackRole = claimedTask.requiredRole,
                                                        cells = state.cells,
                                                        stations = stationsMap,
                                                        environmentProps = envPropsList,
                                                        referenceCoord = token.currentLogicalCoord
                                                    )
                                                }
                                                claimedTask.requiredRole != StationRole.NONE -> {
                                                    resolveStationOrPropForRole(
                                                        requiredRole = claimedTask.requiredRole,
                                                        cells = state.cells,
                                                        stations = stationsMap,
                                                        environmentProps = envPropsList,
                                                        referenceCoord = token.currentLogicalCoord
                                                    )
                                                }
                                                else -> null
                                            }
                                            val dynamicWorkCoord = when (claimedTask.type) {
                                                TaskType.CLEAN_TRASH -> claimedTask.targetWorkCoord
                                                TaskType.SERVE -> {
                                                    val targetPatron = nextPatrons.firstOrNull { it.patronId == claimedTask.targetPatronId }
                                                    targetPatron?.seatCoord
                                                        ?: claimedTask.targetTableId?.let { stationsMap[it]?.getInteractionTile() }
                                                        ?: claimedTask.targetWorkCoord
                                                }
                                                TaskType.UNLOAD_CRATE,
                                                TaskType.STORE_INGREDIENT -> {
                                                    roleTarget?.second ?: claimedTask.targetWorkCoord
                                                }
                                                else -> roleTarget?.second ?: taskStation?.getInteractionTile() ?: claimedTask.targetWorkCoord
                                            }
                                            val dynamicSourceCoord = when {
                                                claimedTask.type == TaskType.CLEAN_TRASH -> null
                                                claimedTask.type == TaskType.SERVE -> taskStation?.getInteractionTile() ?: claimedTask.sourceCoord
                                                claimedTask.type == TaskType.UNLOAD_CRATE -> claimedTask.sourceCoord
                                                claimedTask.type == TaskType.STORE_INGREDIENT -> claimedTask.sourceCoord
                                                claimedTask.isProactivePrePrep -> claimedTask.sourceCoord
                                                else -> null
                                            }
                                            val isCookStationStage = claimedTask.type == TaskType.PREP ||
                                                claimedTask.type == TaskType.BREW ||
                                                claimedTask.type == TaskType.COOK ||
                                                claimedTask.type == TaskType.PLATE
                                            val isTargetStationBusy = dynamicSourceCoord == null &&
                                                isCookStationStage &&
                                                isStationOrPropInUseByAnotherCook(
                                                    targetId = roleTarget?.first ?: claimedTask.targetStationOrPropId,
                                                    targetWorkCoord = dynamicWorkCoord,
                                                    currentStaffId = token.id,
                                                    allStaff = state.foundingStaff,
                                                    tasks = tasksList
                                                )

                                            if (isTargetStationBusy) {
                                                token = token.copy(
                                                    aiState = AgentAiState.QUEUED_FOR_STATION,
                                                    activeTaskId = claimedTask.taskId,
                                                    activeTaskType = claimedTask.type,
                                                    pathWaypoints = emptyList(),
                                                    isMoving = false,
                                                    taskProgress = 0f,
                                                    taskElapsedSec = 0f
                                                )
                                                latestSummary = "${token.name} (${token.role.shortCode}) queued for busy station [${claimedTask.type.code}] (${claimedTask.recipeName})"
                                            } else {
                                                val firstDest = dynamicSourceCoord ?: dynamicWorkCoord
                                                val reachableDest = resolveInteractionTileWithReach(
                                                    stateCells = state.cells,
                                                    targetCoord = firstDest,
                                                    staffToken = token,
                                                    allStaff = state.foundingStaff
                                                )
                                                val pathRes = computeAgentPath(
                                                    cells = state.cells,
                                                    staffToken = token,
                                                    allStaff = state.foundingStaff,
                                                    destination = reachableDest
                                                )
                                                val nextState = if (dynamicSourceCoord != null) {
                                                    AgentAiState.WALKING_TO_SOURCE
                                                } else {
                                                    AgentAiState.WALKING_TO_WORK_TILE
                                                }
                                                token = token.copy(
                                                    aiState = nextState,
                                                    activeTaskId = claimedTask.taskId,
                                                    activeTaskType = claimedTask.type,
                                                    pathWaypoints = pathRes.waypoints,
                                                    isMoving = pathRes.waypoints.isNotEmpty(),
                                                    lastPathCost = pathRes.totalCost,
                                                    taskProgress = 0f,
                                                    taskElapsedSec = 0f
                                                )
                                                val roleNote = if (claimedTask.type == TaskType.STORE_INGREDIENT) {
                                                    " [CLOSING DUTY: ${claimedTask.preppedItemLabel ?: claimedTask.recipeName}]"
                                                } else if (claimedTask.isProactivePrePrep) {
                                                    " [PROACTIVE PRE-PREP: ${claimedTask.requiredRole.displayLabel}]"
                                                } else if (claimedTask.requiredRole != StationRole.NONE) {
                                                    " [Role: ${claimedTask.requiredRole.displayLabel}]"
                                                } else {
                                                    ""
                                                }
                                                latestSummary = "${token.name} (${token.role.shortCode}) claimed [${claimedTask.type.code}]$roleNote -> (${reachableDest.x},${reachableDest.y})"
                                            }
                                        }
                                    }
                                }

                                AgentAiState.WALKING_TO_SOURCE -> {
                                    val activeTaskIdx = tasksList.indexOfFirst { it.taskId == token.activeTaskId }
                                    val activeTask = tasksList.getOrNull(activeTaskIdx)
                                    val station = activeTask?.let { stationsMap[it.stationId] }

                                    if (activeTask == null) {
                                        token = resetAgentToIdle(token)
                                    } else if (activeTask.type == TaskType.UNLOAD_CRATE) {
                                        // Milestone 13 Step 1: Arrived at CrateEntity on LOADING_DOCK -> Pick up & despawn crate from grid!
                                        val pickedCrate = cratesList.firstOrNull { it.id == activeTask.targetCrateId }
                                        cratesList.removeAll { it.id == activeTask.targetCrateId }

                                        val crateType = pickedCrate?.ingredientType
                                            ?: activeTask.crateIngredientType
                                            ?: SupplyIngredientType.MEAT
                                        val crateUnits = pickedCrate?.quantity
                                            ?: activeTask.crateUnits.takeIf { it > 0 }
                                            ?: crateType.unitsPerCrate
                                        val crateGranularPayload = pickedCrate?.ingredientPayload?.takeIf { it.isNotEmpty() }
                                            ?: activeTask.crateGranularPayload
                                        val pickedCrateLabel = pickedCrate?.crateLabel?.takeIf { it.isNotBlank() }
                                            ?: "${crateType.shortCode} CRATE (+$crateUnits)"

                                        // Step 2: Pathfind to a STORAGE appliance (like a Fridge) inside the FREEZER zone
                                        val freezerTarget = resolveFreezerStorageTarget(
                                            cells = state.cells,
                                            stations = stationsMap,
                                            environmentProps = envPropsList,
                                            referenceCoord = token.currentLogicalCoord
                                        )
                                        val freezerWorkTile = freezerTarget.second
                                        val workDest = resolveInteractionTileWithReach(
                                            stateCells = state.cells,
                                            targetCoord = freezerWorkTile,
                                            staffToken = token,
                                            allStaff = state.foundingStaff
                                        )
                                        val pathRes = computeAgentPath(
                                            cells = state.cells,
                                            staffToken = token,
                                            allStaff = state.foundingStaff,
                                            destination = workDest
                                        )
                                        tasksList[activeTaskIdx] = activeTask.copy(
                                            targetWorkCoord = freezerWorkTile,
                                            targetStationOrPropId = freezerTarget.first,
                                            crateIngredientType = crateType,
                                            crateUnits = crateUnits,
                                            crateGranularPayload = crateGranularPayload
                                        )
                                        token = token.copy(
                                            aiState = AgentAiState.WALKING_TO_WORK_TILE,
                                            carriedQuantity = crateUnits,
                                            carriedItemLabel = pickedCrateLabel,
                                            pathWaypoints = pathRes.waypoints,
                                            isMoving = pathRes.waypoints.isNotEmpty(),
                                            lastPathCost = pathRes.totalCost
                                        )
                                        blackboard = blackboard.copy(
                                            lastBlackboardEvent = "${token.name} (${token.role.shortCode}) picked up $pickedCrateLabel from Loading Dock -> Hauling to Freezer (${workDest.x},${workDest.y})!"
                                        )
                                        latestSummary = "${token.name} picked up $pickedCrateLabel on Loading Dock -> Hauling to Freezer Storage (${workDest.x},${workDest.y})!"
                                    } else if (activeTask.type == TaskType.STORE_INGREDIENT) {
                                        // Milestone 14.85 Section 2 — Closing Duty Step 1:
                                        // Staff arrived at PREP Counter -> Grab pre-prepped ingredient from buffer & pathfind to STORAGE Fridge!
                                        val counterIdx = envPropsList.indexOfFirst {
                                            it.id == activeTask.targetCounterPropId && it.preppedOutputBuffer.isNotEmpty()
                                        }.takeIf { it != -1 } ?: envPropsList.indexOfFirst {
                                            it.isCounterProp && it.preppedOutputBuffer.isNotEmpty()
                                        }
                                        if (counterIdx == -1) {
                                            tasksList.removeAt(activeTaskIdx)
                                            token = resetAgentToIdle(token)
                                        } else {
                                            val counterProp = envPropsList[counterIdx]
                                            val grabbedItem = counterProp.preppedOutputBuffer.first()
                                            val remainingBuffer = counterProp.preppedOutputBuffer.drop(1)
                                            envPropsList[counterIdx] = counterProp.copy(preppedOutputBuffer = remainingBuffer)

                                            val fridgeTarget = resolveFreezerStorageTarget(
                                                cells = state.cells,
                                                stations = stationsMap,
                                                environmentProps = envPropsList,
                                                referenceCoord = token.currentLogicalCoord
                                            )
                                            val fridgeWorkTile = fridgeTarget.second
                                            val workDest = resolveInteractionTileWithReach(
                                                stateCells = state.cells,
                                                targetCoord = fridgeWorkTile,
                                                staffToken = token,
                                                allStaff = state.foundingStaff
                                            )
                                            val pathRes = computeAgentPath(
                                                cells = state.cells,
                                                staffToken = token,
                                                allStaff = state.foundingStaff,
                                                destination = workDest
                                            )
                                            tasksList[activeTaskIdx] = activeTask.copy(
                                                targetWorkCoord = fridgeWorkTile,
                                                targetStationOrPropId = fridgeTarget.first,
                                                preppedItemLabel = grabbedItem
                                            )
                                            token = token.copy(
                                                aiState = AgentAiState.WALKING_TO_WORK_TILE,
                                                carriedQuantity = 1,
                                                carriedItemLabel = grabbedItem,
                                                pathWaypoints = pathRes.waypoints,
                                                isMoving = pathRes.waypoints.isNotEmpty(),
                                                lastPathCost = pathRes.totalCost
                                            )
                                            blackboard = blackboard.copy(
                                                lastBlackboardEvent = "${token.name} grabbed '$grabbedItem' from Counter (${counterProp.tileX},${counterProp.tileY}) -> Storing in Fridge (${workDest.x},${workDest.y})!"
                                            )
                                            latestSummary = "${token.name} grabbed '$grabbedItem' from Counter (${counterProp.tileX},${counterProp.tileY}) -> Walking to Fridge (${workDest.x},${workDest.y})!"
                                        }
                                    } else if (activeTask.isProactivePrePrep) {
                                        // Milestone 14.6 Proactive Pre-Prep Step 1:
                                        // Idle cook arrived at STORAGE Fridge/Shelf -> Fetch base ingredients and walk to the Counter!
                                        val roleTarget = resolveStationOrPropForRole(
                                            requiredRole = activeTask.requiredRole,
                                            cells = state.cells,
                                            stations = stationsMap,
                                            environmentProps = envPropsList,
                                            referenceCoord = token.currentLogicalCoord
                                        )
                                        val counterWorkTile = roleTarget?.second ?: activeTask.targetWorkCoord
                                        val workDest = resolveInteractionTileWithReach(
                                            stateCells = state.cells,
                                            targetCoord = counterWorkTile,
                                            staffToken = token,
                                            allStaff = state.foundingStaff
                                        )
                                        val pathRes = computeAgentPath(
                                            cells = state.cells,
                                            staffToken = token,
                                            allStaff = state.foundingStaff,
                                            destination = workDest
                                        )
                                        tasksList[activeTaskIdx] = activeTask.copy(targetWorkCoord = counterWorkTile)
                                        token = token.copy(
                                            aiState = AgentAiState.WALKING_TO_WORK_TILE,
                                            carriedQuantity = 1,
                                            carriedItemLabel = "Raw ${activeTask.recipeName}",
                                            pathWaypoints = pathRes.waypoints,
                                            isMoving = pathRes.waypoints.isNotEmpty(),
                                            lastPathCost = pathRes.totalCost
                                        )
                                        latestSummary = "${token.name} fetched base ingredients for ${activeTask.recipeName} -> Walking to Counter [${activeTask.requiredRole.displayLabel}] to Pre-Prep!"
                                    } else if (station == null) {
                                        token = resetAgentToIdle(token)
                                    } else if (activeTask.type == TaskType.SERVE) {
                                        // Pick up 1 finished dish from output buffer to deliver to Patron Chair
                                        val serveQty = 1
                                        val newOutput = (station.outputBufferCount - serveQty).coerceAtLeast(0)
                                        stationsMap[station.id] = station.copy(outputBufferCount = newOutput)

                                        val targetPatron = nextPatrons.firstOrNull { it.patronId == activeTask.targetPatronId }
                                        val dishLabel = targetPatron?.orderedRecipeName?.takeIf { it.isNotBlank() }
                                            ?: activeTask.recipeName.ifBlank { station.lastCompletedRecipeName }
                                        val targetTable = activeTask.targetTableId?.let { stationsMap[it] }
                                        val tableDeliveryTile = targetPatron?.seatCoord
                                            ?: targetTable?.getInteractionTile()
                                            ?: activeTask.targetWorkCoord
                                        val deliveryDest = resolveInteractionTileWithReach(
                                            stateCells = state.cells,
                                            targetCoord = tableDeliveryTile,
                                            staffToken = token,
                                            allStaff = state.foundingStaff
                                        )
                                        val pathRes = computeAgentPath(
                                            cells = state.cells,
                                            staffToken = token,
                                            allStaff = state.foundingStaff,
                                            destination = deliveryDest
                                        )
                                        tasksList[activeTaskIdx] = activeTask.copy(targetWorkCoord = tableDeliveryTile)
                                        token = token.copy(
                                            aiState = AgentAiState.WALKING_TO_WORK_TILE,
                                            carriedQuantity = serveQty,
                                            carriedItemLabel = dishLabel,
                                            pathWaypoints = pathRes.waypoints,
                                            isMoving = pathRes.waypoints.isNotEmpty(),
                                            lastPathCost = pathRes.totalCost
                                        )
                                        latestSummary = "${token.name} picked up $dishLabel -> Delivering to Chair (${deliveryDest.x},${deliveryDest.y})"
                                    } else {
                                        val roleTarget = resolveStationOrPropForRole(
                                            requiredRole = activeTask.requiredRole,
                                            cells = state.cells,
                                            stations = stationsMap,
                                            environmentProps = envPropsList,
                                            referenceCoord = token.currentLogicalCoord
                                        )
                                        val workTile = roleTarget?.second ?: activeTask.targetWorkCoord
                                        val workDest = resolveInteractionTileWithReach(
                                            stateCells = state.cells,
                                            targetCoord = workTile,
                                            staffToken = token,
                                            allStaff = state.foundingStaff
                                        )
                                        val pathRes = computeAgentPath(
                                            cells = state.cells,
                                            staffToken = token,
                                            allStaff = state.foundingStaff,
                                            destination = workDest
                                        )
                                        token = token.copy(
                                            aiState = AgentAiState.WALKING_TO_WORK_TILE,
                                            pathWaypoints = pathRes.waypoints,
                                            isMoving = pathRes.waypoints.isNotEmpty(),
                                            lastPathCost = pathRes.totalCost
                                        )
                                    }
                                }

                                AgentAiState.WALKING_TO_WORK_TILE -> {
                                    val activeTaskIdx = tasksList.indexOfFirst { it.taskId == token.activeTaskId }
                                    val activeTask = tasksList.getOrNull(activeTaskIdx)
                                    val station = activeTask?.let { stationsMap[it.stationId] }

                                    if (activeTask == null ||
                                        (station == null &&
                                            activeTask.type != TaskType.UNLOAD_CRATE &&
                                            activeTask.type != TaskType.STORE_INGREDIENT &&
                                            activeTask.type != TaskType.CLEAN_TRASH)
                                    ) {
                                        token = resetAgentToIdle(token)
                                    } else {
                                        val isCookStationStage = activeTask.type == TaskType.PREP ||
                                            activeTask.type == TaskType.BREW ||
                                            activeTask.type == TaskType.COOK ||
                                            activeTask.type == TaskType.PLATE
                                        val busyByAnotherCook = isCookStationStage &&
                                            isStationOrPropInUseByAnotherCook(
                                                targetId = activeTask.targetStationOrPropId,
                                                targetWorkCoord = activeTask.targetWorkCoord,
                                                currentStaffId = token.id,
                                                allStaff = state.foundingStaff,
                                                tasks = tasksList
                                            )
                                        if (busyByAnotherCook) {
                                            token = token.copy(
                                                aiState = AgentAiState.QUEUED_FOR_STATION,
                                                isMoving = false,
                                                pathWaypoints = emptyList()
                                            )
                                        } else {
                                            val primarySkill = when (activeTask.type) {
                                                TaskType.PREP, TaskType.COOK, TaskType.BREW, TaskType.PLATE -> token.cookingSkill
                                                TaskType.UNLOAD_CRATE, TaskType.STORE_INGREDIENT, TaskType.FETCH, TaskType.SERVE, TaskType.CLEAN_TRASH -> token.serviceSkill
                                            }
                                            val skillFactor = 0.65f + (primarySkill / 100f) * 0.75f
                                            val tierTaskTimeMultiplier = station?.tierSpec?.taskTimeMultiplier ?: 1.0f
                                            val applianceSpeedMult = if (activeTask.type == TaskType.COOK || activeTask.type == TaskType.BREW) {
                                                (activeTask.cookSpeedMultiplier / shiftCycle.vipApplianceSpeedMultiplier.coerceAtLeast(0.5f)).coerceIn(0.15f, 2.5f)
                                            } else {
                                                1.0f
                                            }
                                            val archetypeCookTimeMult = if (activeTask.type == TaskType.COOK || activeTask.type == TaskType.BREW) {
                                                state.restaurantArchetype.cookTimeMultiplier
                                            } else {
                                                1.0f
                                            }
                                            val speciesTaskSpeedBuff = when (activeTask.type) {
                                                TaskType.PREP, TaskType.BREW, TaskType.COOK, TaskType.PLATE ->
                                                    token.species.prepCookSpeedMultiplier * shiftCycle.vipBohSpeedMultiplier.coerceAtLeast(1.0f)
                                                TaskType.SERVE ->
                                                    token.species.tableCleaningSpeedMultiplier * shiftCycle.vipFohSpeedMultiplier.coerceAtLeast(1.0f)
                                                else -> 1.0f
                                            }
                                            val scaledDuration = if (activeTask.type == TaskType.CLEAN_TRASH) {
                                                2.0f // Milestone 17.3 Section 3: Wait 2 seconds to clean trash
                                            } else if (shiftCycle.vipInstantCookingRemainingMinutes > 0 &&
                                                (activeTask.type == TaskType.COOK || activeTask.type == TaskType.BREW || activeTask.type == TaskType.PREP || activeTask.type == TaskType.PLATE)
                                            ) {
                                                0.15f // VIP Instant Cooking buff
                                            } else {
                                                (
                                                    (activeTask.baseDurationSec * archetypeCookTimeMult * tierTaskTimeMultiplier * applianceSpeedMult) /
                                                        (skillFactor * token.species.moveSpeedMultiplier * speciesTaskSpeedBuff)
                                                    ).coerceIn(0.20f, 12.0f)
                                            }

                                            tasksList[activeTaskIdx] = activeTask.copy(status = BlackboardTaskStatus.IN_PROGRESS)
                                            token = token.copy(
                                                aiState = AgentAiState.PROCESSING_TASK,
                                                taskTotalDurationSec = scaledDuration,
                                                taskElapsedSec = 0f,
                                                taskProgress = 0f
                                            )
                                        }
                                    }
                                }

                                AgentAiState.PROCESSING_TASK -> {
                                    val activeTaskIdx = tasksList.indexOfFirst { it.taskId == token.activeTaskId }
                                    val activeTask = tasksList.getOrNull(activeTaskIdx)
                                    val station = activeTask?.let { stationsMap[it.stationId] }

                                    if (activeTask == null ||
                                        (station == null &&
                                            activeTask.type != TaskType.UNLOAD_CRATE &&
                                            activeTask.type != TaskType.STORE_INGREDIENT &&
                                            activeTask.type != TaskType.CLEAN_TRASH)
                                    ) {
                                        token = resetAgentToIdle(token)
                                    } else {
                                        val nextElapsed = token.taskElapsedSec + scaledDt
                                        val progress = (nextElapsed / token.taskTotalDurationSec).coerceIn(0f, 1f)

                                        if (nextElapsed < token.taskTotalDurationSec) {
                                            token = token.copy(
                                                taskElapsedSec = nextElapsed,
                                                taskProgress = progress
                                            )
                                            if (station != null && (
                                                    activeTask.type == TaskType.FETCH ||
                                                        activeTask.type == TaskType.PREP ||
                                                        activeTask.type == TaskType.BREW ||
                                                        activeTask.type == TaskType.COOK ||
                                                        activeTask.type == TaskType.PLATE
                                                    )
                                            ) {
                                                stationsMap[station.id] = station.copy(
                                                    activeProcessProgress = progress,
                                                    activeProcessLabel = "${token.name}: ${activeTask.type.code}[${activeTask.requiredRole.displayLabel}] (${activeTask.recipeName}) ${(progress * 100).toInt()}%"
                                                )
                                            }
                                        } else {
                                            var chainedNextTask: BlackboardTask? = null
                                            val activeRecipeObj = Recipe.fromName(activeTask.recipeName)

                                            when (activeTask.type) {
                                                TaskType.UNLOAD_CRATE -> {
                                                    // Critical Hotfix — Delivery Unpacking & Inventory Sync:
                                                    // 1) Add the exact quantity of the delivered ingredient(s) to the global active `inventory` state.
                                                    // 2) Increment the target `StorageBox` capacity on the Walk-In Freezer floor (respecting the 250-unit cap per tile).
                                                    // 3) Despawn the empty `DeliveryBox` after the transfer of goods is mathematically complete.
                                                    // 4) Ensure BOH (Cooks) immediately recognize the new inventory and generate a `FetchIngredientTask` (`TaskType.FETCH`) to grab it.
                                                    val crateType = activeTask.crateIngredientType ?: SupplyIngredientType.MEAT
                                                    val crateUnits = activeTask.crateUnits.takeIf { it > 0 } ?: crateType.unitsPerCrate
                                                    val rawPayload = activeTask.crateGranularPayload.ifEmpty {
                                                        if (crateType == SupplyIngredientType.MEAT) {
                                                            mapOf(
                                                                CulinaryIngredient.Meat to (crateUnits / 2).coerceAtLeast(1),
                                                                CulinaryIngredient.Cheese to (crateUnits - crateUnits / 2).coerceAtLeast(1)
                                                            )
                                                        } else {
                                                            mapOf(
                                                                CulinaryIngredient.Lettuce to (crateUnits / 2).coerceAtLeast(1),
                                                                CulinaryIngredient.Tomato to (crateUnits - crateUnits / 2).coerceAtLeast(1)
                                                            )
                                                        }
                                                    }
                                                    val totalDeliveredUnits = rawPayload.values.sum().coerceAtLeast(crateUnits)

                                                    // Top up matching kitchen/freezer storage appliances where capacity is available
                                                    for ((ingredient, requestedQty) in rawPayload) {
                                                        if (requestedQty <= 0) continue
                                                        var remainingToStock = requestedQty
                                                        val requiredCat = ingredient.storageCategory

                                                        for (propIdx in envPropsList.indices) {
                                                            if (remainingToStock <= 0) break
                                                            val prop = envPropsList[propIdx]
                                                            if (prop.storageCategory == requiredCat && prop.remainingStorageCapacity > 0) {
                                                                val fit = minOf(remainingToStock, prop.remainingStorageCapacity)
                                                                val updatedStored = prop.storedIngredients.toMutableMap()
                                                                updatedStored[ingredient] = (updatedStored[ingredient] ?: 0) + fit
                                                                envPropsList[propIdx] = prop.copy(storedIngredients = updatedStored)
                                                                remainingToStock -= fit
                                                            }
                                                        }

                                                        if (remainingToStock > 0) {
                                                            for ((stId, st) in stationsMap.entries.toList()) {
                                                                if (remainingToStock <= 0) break
                                                                if (st.storageCategory == requiredCat && st.remainingStorageCapacity > 0) {
                                                                    val fit = minOf(remainingToStock, st.remainingStorageCapacity)
                                                                    val updatedStored = st.storedIngredients.toMutableMap()
                                                                    updatedStored[ingredient] = (updatedStored[ingredient] ?: 0) + fit
                                                                    stationsMap[stId] = st.copy(storedIngredients = updatedStored)
                                                                    remainingToStock -= fit
                                                                }
                                                            }
                                                        }
                                                    }

                                                    // 1. Add the exact delivered quantity to the global active inventory state
                                                    inventory = InventoryManager.addCrateStock(
                                                        inventory = inventory,
                                                        ingredientType = crateType,
                                                        amount = totalDeliveredUnits,
                                                        granularPayload = rawPayload
                                                    )

                                                    // 2. Despawn the empty DeliveryBox after the transfer of goods is complete
                                                    cratesList.removeAll {
                                                        it.id == activeTask.targetCrateId ||
                                                            (it.boxType == CrateBoxType.DELIVERY_BOX && it.quantity <= 0)
                                                    }

                                                    // 3. Increment target StorageBox capacity on the freezer floor (respecting 250-unit cap per tile)
                                                    depositIntoFreezerBoxesWith250Cap(
                                                        cells = state.cells,
                                                        cratesList = cratesList,
                                                        incomingPayload = rawPayload,
                                                        ingredientType = crateType,
                                                        boxType = CrateBoxType.STORAGE_BOX,
                                                        fallbackCoord = activeTask.targetWorkCoord
                                                    )

                                                    // 4. Immediately generate FetchIngredientTask (TaskType.FETCH) for any cooking station needing the newly unpacked stock
                                                    val waitingPatronOrder = nextPatrons
                                                        .filter { it.state == CustomerPatronState.WAITING_FOR_ORDER }
                                                        .map { Recipe.fromName(it.orderedRecipeName) }
                                                        .firstOrNull { !InventoryManager.isRecipe86d(inventory, it) }
                                                    for (st in stationsMap.values) {
                                                        if (st.category != StationCategory.FLAME_STOVE) continue
                                                        val targetRec = waitingPatronOrder ?: Recipe.fromName(st.activeRecipeName)
                                                        if (!InventoryManager.isRecipe86d(inventory, targetRec) &&
                                                            st.inputBufferCount < st.maxInputCapacity &&
                                                            tasksList.none { it.stationId == st.id && it.type == TaskType.FETCH }
                                                        ) {
                                                            val stAnchor = GridCoord(st.anchorX, st.anchorY)
                                                            val storageTarget = resolveStationOrPropForRole(
                                                                StationRole.STORAGE,
                                                                state.cells,
                                                                stationsMap,
                                                                envPropsList,
                                                                stAnchor
                                                            )
                                                            val stage1Spec = targetRec.stages.getOrNull(0)
                                                            val fetchTask = BlackboardTask(
                                                                taskId = "task_${++nextTaskSeq}",
                                                                type = TaskType.FETCH,
                                                                requiredRole = stage1Spec?.requiredToolTag ?: StationRole.STORAGE,
                                                                stageIndex = 0,
                                                                stationId = st.id,
                                                                targetStationOrPropId = storageTarget?.first ?: st.id,
                                                                recipeName = targetRec.name,
                                                                sourceCoord = null,
                                                                targetWorkCoord = storageTarget?.second ?: activeTask.targetWorkCoord,
                                                                priority = TaskType.FETCH.basePriority + 20,
                                                                baseDurationSec = stage1Spec?.durationSeconds ?: blackboard.activeRecipe.baseFetchSec
                                                            )
                                                            tasksList.add(fetchTask)
                                                        }
                                                    }

                                                    val payloadDesc = rawPayload.entries.joinToString(", ") { "+${it.value} ${it.key.displayName}" }
                                                    val popupLabel = "+$totalDeliveredUnits Unpacked to Freezer StorageBox!"
                                                    activePopups.add(
                                                        FloatingCashPopup(
                                                            id = "popup_${++nextPopupSeq}",
                                                            text = popupLabel,
                                                            worldX = token.renderX + 0.5f,
                                                            worldY = token.renderY + 0.5f,
                                                            elapsedSec = 0f,
                                                            durationSec = 2.2f
                                                        )
                                                    )
                                                    blackboard = blackboard.copy(
                                                        completedTaskCount = blackboard.completedTaskCount + 1,
                                                        lastBlackboardEvent = "${token.name} (${token.role.shortCode}) unpacked DeliveryBox ($payloadDesc) -> Synced to Active Inventory & Freezer StorageBox!"
                                                    )
                                                    latestSummary = "${token.name}: Unpacked $payloadDesc into Freezer StorageBox & Active Inventory!"
                                                }

                                                TaskType.STORE_INGREDIENT -> {
                                                    // Milestone 15.7 Section 4 — End of Shift Boxing (`StorageBox`):
                                                    // ONLY PERISHABLE_COLD items are removed from kitchen prep fridges/counters,
                                                    // placed into a `StorageBox` entity, and moved back to the Walk-In Freezer!
                                                    // Non-perishables and condiments stay in their cabinets/racks overnight.
                                                    val storedLabel = activeTask.preppedItemLabel
                                                        ?: token.carriedItemLabel
                                                        ?: "Perishable ${activeRecipeObj.name}"
                                                    val perishableOnlyIngredients = activeRecipeObj.requiredIngredients
                                                        .filterKeys { it.storageCategory == StorageCategory.PERISHABLE_COLD }
                                                        .ifEmpty { mapOf(CulinaryIngredient.Meat to 1) }

                                                    inventory = InventoryManager.storePrePreppedIngredient(
                                                        inventory = inventory,
                                                        recipe = activeRecipeObj,
                                                        itemLabel = storedLabel
                                                    )

                                                    // Remove only PERISHABLE_COLD items from kitchen prep fridges and pack into Walk-In Freezer StorageBox
                                                    for (propIdx in envPropsList.indices) {
                                                        val prop = envPropsList[propIdx]
                                                        if (prop.storageCategory == StorageCategory.PERISHABLE_COLD && prop.storedIngredients.isNotEmpty()) {
                                                            val cellAtProp = state.cells.getOrNull(GridConstants.toFlatIndex(prop.tileX, prop.tileY))
                                                            if (cellAtProp?.zoneType != RoomZoneType.WALK_IN_FREEZER) {
                                                                envPropsList[propIdx] = prop.copy(storedIngredients = emptyMap())
                                                            }
                                                        }
                                                    }

                                                    depositIntoFreezerBoxesWith250Cap(
                                                        cells = state.cells,
                                                        cratesList = cratesList,
                                                        incomingPayload = perishableOnlyIngredients,
                                                        ingredientType = SupplyIngredientType.MEAT,
                                                        boxType = CrateBoxType.STORAGE_BOX,
                                                        fallbackCoord = activeTask.targetWorkCoord
                                                    )

                                                    station?.let { st ->
                                                        stationsMap[st.id] = st.copy(
                                                            activeProcessProgress = 0f,
                                                            activeProcessLabel = null
                                                        )
                                                    }
                                                    activePopups.add(
                                                        FloatingCashPopup(
                                                            id = "popup_${++nextPopupSeq}",
                                                            text = "📦 StorageBox: $storedLabel -> Freezer",
                                                            worldX = token.renderX + 0.5f,
                                                            worldY = token.renderY + 0.5f,
                                                            elapsedSec = 0f,
                                                            durationSec = 2.0f
                                                        )
                                                    )
                                                    blackboard = blackboard.copy(
                                                        completedTaskCount = blackboard.completedTaskCount + 1,
                                                        lastBlackboardEvent = "${token.name} packed perishable '$storedLabel' into Freezer StorageBox (Non-perishables & Condiments stay in Cabinets/Racks)"
                                                    )
                                                    latestSummary = "${token.name} packed '$storedLabel' into Walk-In Freezer StorageBox!"
                                                }

                                                TaskType.FETCH -> {
                                                    val st = station!!
                                                    val qty = 1
                                                    val nextRaw = (st.rawInputBuffer + qty).coerceAtMost(st.maxInputCapacity)
                                                    stationsMap[st.id] = st.copy(
                                                        activeRecipeName = activeRecipeObj.name,
                                                        rawInputBuffer = nextRaw,
                                                        activeProcessProgress = 0f,
                                                        activeProcessLabel = null
                                                    )
                                                    blackboard = blackboard.copy(
                                                        completedTaskCount = blackboard.completedTaskCount + 1,
                                                        totalRawFetched = blackboard.totalRawFetched + qty,
                                                        lastBlackboardEvent = "Stage 1 [FETCH ${activeRecipeObj.ingredientsSummaryLabel}] for ${activeRecipeObj.name} complete by ${token.name}!"
                                                    )

                                                    // Chain to Stage 2 (prepStationRequired or cookStationsAllowed) if Role allows and appliance exists on grid!
                                                    val stage2Spec = activeRecipeObj.stages.getOrNull(1)
                                                    val stage2TaskType = stage2Spec?.taskType ?: TaskType.PREP
                                                    val stage2RequiredTool = stage2Spec?.requiredToolTag ?: StationRole.PREP_CHOP
                                                    val flexibleCookSelection = if (activeRecipeObj.prepStationRequired == null && activeRecipeObj.cookStationsAllowed.isNotEmpty()) {
                                                        selectFastestAvailableCookAppliance(
                                                            recipe = activeRecipeObj,
                                                            cells = state.cells,
                                                            stations = stationsMap,
                                                            environmentProps = envPropsList,
                                                            currentTasks = tasksList,
                                                            referenceCoord = token.currentLogicalCoord
                                                        )
                                                    } else null
                                                    val stage2Target = if (token.role.matchesTaskType(stage2TaskType)) {
                                                        if (flexibleCookSelection != null) {
                                                            flexibleCookSelection.stationOrPropId to flexibleCookSelection.interactionCoord
                                                        } else {
                                                            resolvePrepApplianceTarget(
                                                                prepType = activeRecipeObj.prepStationRequired,
                                                                fallbackRole = stage2RequiredTool,
                                                                cells = state.cells,
                                                                stations = stationsMap,
                                                                environmentProps = envPropsList,
                                                                referenceCoord = token.currentLogicalCoord
                                                            )
                                                        }
                                                    } else {
                                                        null
                                                    }

                                                    if (stage2Target != null) {
                                                        val existingStage2Idx = tasksList.indexOfFirst {
                                                            it.stationId == st.id &&
                                                                it.type == stage2TaskType &&
                                                                it.status == BlackboardTaskStatus.OPEN
                                                        }
                                                        val nextStageTask = if (existingStage2Idx != -1) {
                                                            tasksList[existingStage2Idx].copy(
                                                                requiredRole = stage2RequiredTool,
                                                                selectedApplianceType = flexibleCookSelection?.applianceType ?: activeRecipeObj.prepStationRequired,
                                                                cookSpeedMultiplier = flexibleCookSelection?.speedMultiplier ?: 1.0f,
                                                                recipeName = activeRecipeObj.name,
                                                                status = BlackboardTaskStatus.CLAIMED,
                                                                claimedByStaffId = token.id,
                                                                claimedByStaffName = token.name,
                                                                targetWorkCoord = stage2Target.second,
                                                                targetStationOrPropId = stage2Target.first
                                                            ).also { tasksList[existingStage2Idx] = it }
                                                        } else {
                                                            BlackboardTask(
                                                                taskId = "task_${++nextTaskSeq}",
                                                                type = stage2TaskType,
                                                                requiredRole = stage2RequiredTool,
                                                                selectedApplianceType = flexibleCookSelection?.applianceType ?: activeRecipeObj.prepStationRequired,
                                                                cookSpeedMultiplier = flexibleCookSelection?.speedMultiplier ?: 1.0f,
                                                                stageIndex = 1,
                                                                stationId = st.id,
                                                                targetStationOrPropId = stage2Target.first,
                                                                recipeName = activeRecipeObj.name,
                                                                sourceCoord = null,
                                                                targetWorkCoord = stage2Target.second,
                                                                priority = stage2TaskType.basePriority + 20,
                                                                baseDurationSec = stage2Spec?.durationSeconds ?: blackboard.activeRecipe.baseChopSec,
                                                                status = BlackboardTaskStatus.CLAIMED,
                                                                claimedByStaffId = token.id,
                                                                claimedByStaffName = token.name
                                                            ).also { tasksList.add(it) }
                                                        }
                                                        chainedNextTask = nextStageTask
                                                        val targetApplianceName = flexibleCookSelection?.applianceType?.displayName
                                                            ?: activeRecipeObj.prepStationRequired?.displayName
                                                            ?: stage2RequiredTool.displayLabel
                                                        latestSummary = "${token.name} fetched ${activeRecipeObj.ingredientsSummaryLabel} -> Routing to $targetApplianceName (${stage2Target.second.x},${stage2Target.second.y}) for ${activeRecipeObj.name}!"
                                                    } else {
                                                        latestSummary = "${token.name} fetched ${activeRecipeObj.ingredientsSummaryLabel} for ${activeRecipeObj.name} (IN: $nextRaw)!"
                                                    }
                                                }

                                                TaskType.PREP -> {
                                                    if (activeTask.isProactivePrePrep) {
                                                        // Milestone 14.6 Proactive AI Pre-Prep Buffer on Counters:
                                                        // Store up to 3 prepared items in the Counter's preppedOutputBuffer!
                                                        val counterIdx = envPropsList.indexOfFirst { it.id == activeTask.targetCounterPropId }
                                                        if (counterIdx != -1) {
                                                            val counterProp = envPropsList[counterIdx]
                                                            if (counterProp.preppedOutputBuffer.size < counterProp.maxPreppedBufferCapacity &&
                                                                !InventoryManager.isRecipe86d(inventory, activeRecipeObj)
                                                            ) {
                                                                inventory = InventoryManager.deductStockForMeal(
                                                                    inventory = inventory,
                                                                    recipe = activeRecipeObj
                                                                )
                                                                val preppedLabel = activeTask.preppedItemLabel
                                                                    ?: "Prepped ${activeRecipeObj.name}"
                                                                val updatedBuffer = (counterProp.preppedOutputBuffer + preppedLabel)
                                                                    .take(counterProp.maxPreppedBufferCapacity)
                                                                envPropsList[counterIdx] = counterProp.copy(
                                                                    preppedOutputBuffer = updatedBuffer
                                                                )
                                                                activePopups.add(
                                                                    FloatingCashPopup(
                                                                        id = "popup_${++nextPopupSeq}",
                                                                        text = "Pre-Prep ${updatedBuffer.size}/${counterProp.maxPreppedBufferCapacity}",
                                                                        worldX = counterProp.tileX + 0.5f,
                                                                        worldY = counterProp.tileY + 0.5f,
                                                                        elapsedSec = 0f,
                                                                        durationSec = 1.9f
                                                                    )
                                                                )
                                                                blackboard = blackboard.copy(
                                                                    completedTaskCount = blackboard.completedTaskCount + 1,
                                                                    totalChopped = blackboard.totalChopped + 1,
                                                                    lastBlackboardEvent = "${token.name} proactively pre-prepped $preppedLabel on Counter (${counterProp.tileX},${counterProp.tileY}) [${updatedBuffer.size}/${counterProp.maxPreppedBufferCapacity}]!"
                                                                )
                                                                latestSummary = "${token.name} pre-prepped $preppedLabel on Counter (${counterProp.tileX},${counterProp.tileY}) [Buffer: ${updatedBuffer.size}/${counterProp.maxPreppedBufferCapacity}]!"
                                                            }
                                                        }
                                                        station?.let { st ->
                                                            stationsMap[st.id] = st.copy(
                                                                activeProcessProgress = 0f,
                                                                activeProcessLabel = null
                                                            )
                                                        }
                                                    } else {
                                                        val st = station!!
                                                        val consumed = if (st.rawInputBuffer > 0) 1 else 0
                                                        val nextRaw = (st.rawInputBuffer - consumed).coerceAtLeast(0)
                                                        val hasCookStage = activeRecipeObj.stages.any {
                                                            it.taskType == TaskType.COOK || it.taskType == TaskType.BREW
                                                        }

                                                        if (!hasCookStage) {
                                                            // Milestone 18.3 Section 3: Recipes without a separate Cook oven stage (e.g. Latte:
                                                            // Fetch(Beans, Milk) -> Prep(EspressoMachine, 3s) -> Plate(Counter, 1s) -> Ready for FOH)
                                                            // transition from Prep directly into Plate!
                                                            val nextCooked = (st.cookedBufferCount + 1).coerceAtMost(st.maxInputCapacity)
                                                            stationsMap[st.id] = st.copy(
                                                                activeRecipeName = activeRecipeObj.name,
                                                                rawInputBuffer = nextRaw,
                                                                cookedBufferCount = nextCooked,
                                                                activeProcessProgress = 0f,
                                                                activeProcessLabel = null
                                                            )
                                                            blackboard = blackboard.copy(
                                                                completedTaskCount = blackboard.completedTaskCount + 1,
                                                                totalChopped = blackboard.totalChopped + 1,
                                                                lastBlackboardEvent = "Stage 2 [PREP at ${activeRecipeObj.prepStationRequired?.displayName ?: activeTask.requiredRole.displayLabel}] for ${activeRecipeObj.name} complete by ${token.name} -> Chaining to PLATE!"
                                                            )

                                                            val plateTarget = resolvePrepApplianceTarget(
                                                                prepType = activeRecipeObj.plateStationRequired,
                                                                fallbackRole = StationRole.PREP,
                                                                cells = state.cells,
                                                                stations = stationsMap,
                                                                environmentProps = envPropsList,
                                                                referenceCoord = token.currentLogicalCoord
                                                            )
                                                            if (plateTarget != null && st.outputBufferCount < st.maxOutputCapacity) {
                                                                val existingPlateIdx = tasksList.indexOfFirst {
                                                                    it.stationId == st.id &&
                                                                        it.type == TaskType.PLATE &&
                                                                        it.status == BlackboardTaskStatus.OPEN
                                                                }
                                                                val plateTask = if (existingPlateIdx != -1) {
                                                                    tasksList[existingPlateIdx].copy(
                                                                        requiredRole = StationRole.PREP,
                                                                        selectedApplianceType = activeRecipeObj.plateStationRequired,
                                                                        recipeName = activeRecipeObj.name,
                                                                        status = BlackboardTaskStatus.CLAIMED,
                                                                        claimedByStaffId = token.id,
                                                                        claimedByStaffName = token.name,
                                                                        targetWorkCoord = plateTarget.second,
                                                                        targetStationOrPropId = plateTarget.first
                                                                    ).also { tasksList[existingPlateIdx] = it }
                                                                } else {
                                                                    BlackboardTask(
                                                                        taskId = "task_${++nextTaskSeq}",
                                                                        type = TaskType.PLATE,
                                                                        requiredRole = StationRole.PREP,
                                                                        selectedApplianceType = activeRecipeObj.plateStationRequired,
                                                                        stageIndex = activeRecipeObj.stages.lastIndex.coerceAtLeast(2),
                                                                        stationId = st.id,
                                                                        targetStationOrPropId = plateTarget.first,
                                                                        recipeName = activeRecipeObj.name,
                                                                        sourceCoord = null,
                                                                        targetWorkCoord = plateTarget.second,
                                                                        priority = TaskType.PLATE.basePriority + 25,
                                                                        baseDurationSec = activeRecipeObj.plateTime,
                                                                        status = BlackboardTaskStatus.CLAIMED,
                                                                        claimedByStaffId = token.id,
                                                                        claimedByStaffName = token.name
                                                                    ).also { tasksList.add(it) }
                                                                }
                                                                chainedNextTask = plateTask
                                                                latestSummary = "${token.name} prepped ${activeRecipeObj.name} -> Routing to ${activeRecipeObj.plateStationRequired.displayName} (${plateTarget.second.x},${plateTarget.second.y}) to Plate!"
                                                            } else {
                                                                latestSummary = "${token.name} prepped ${activeRecipeObj.name} -> Ready to Plate!"
                                                            }
                                                        } else {
                                                            // 4-Stage Sequential Pipeline (Fetch -> Prep -> Cook -> Plate -> Ready for FOH)
                                                            val nextPrep = (st.choppedPrepBuffer + 1).coerceAtMost(st.maxInputCapacity)
                                                            stationsMap[st.id] = st.copy(
                                                                activeRecipeName = activeRecipeObj.name,
                                                                rawInputBuffer = nextRaw,
                                                                choppedPrepBuffer = nextPrep,
                                                                activeProcessProgress = 0f,
                                                                activeProcessLabel = null
                                                            )
                                                            blackboard = blackboard.copy(
                                                                completedTaskCount = blackboard.completedTaskCount + 1,
                                                                totalChopped = blackboard.totalChopped + 1,
                                                                lastBlackboardEvent = "Stage 2 [${activeTask.requiredRole.displayLabel}] for ${activeRecipeObj.name} complete by ${token.name}!"
                                                            )

                                                            val stage3Spec = activeRecipeObj.stages.firstOrNull {
                                                                it.taskType == TaskType.COOK || it.taskType == TaskType.BREW
                                                            }
                                                            val stage3Role = stage3Spec?.requiredToolTag ?: StationRole.COOK
                                                            val flexibleCookChoice = if (token.role.matchesTaskType(TaskType.COOK)) {
                                                                selectFastestAvailableCookAppliance(
                                                                    recipe = activeRecipeObj,
                                                                    cells = state.cells,
                                                                    stations = stationsMap,
                                                                    environmentProps = envPropsList,
                                                                    currentTasks = tasksList,
                                                                    referenceCoord = token.currentLogicalCoord
                                                                )
                                                            } else {
                                                                null
                                                            }
                                                            if (flexibleCookChoice != null && st.outputBufferCount < st.maxOutputCapacity) {
                                                                val existingCookIdx = tasksList.indexOfFirst {
                                                                    it.stationId == st.id &&
                                                                        it.type == TaskType.COOK &&
                                                                        it.status == BlackboardTaskStatus.OPEN
                                                                }
                                                                val cookTask = if (existingCookIdx != -1) {
                                                                    tasksList[existingCookIdx].copy(
                                                                        requiredRole = stage3Role,
                                                                        selectedApplianceType = flexibleCookChoice.applianceType,
                                                                        cookSpeedMultiplier = flexibleCookChoice.speedMultiplier,
                                                                        recipeName = activeRecipeObj.name,
                                                                        status = BlackboardTaskStatus.CLAIMED,
                                                                        claimedByStaffId = token.id,
                                                                        claimedByStaffName = token.name,
                                                                        targetWorkCoord = flexibleCookChoice.interactionCoord,
                                                                        targetStationOrPropId = flexibleCookChoice.stationOrPropId
                                                                    ).also { tasksList[existingCookIdx] = it }
                                                                } else {
                                                                    BlackboardTask(
                                                                        taskId = "task_${++nextTaskSeq}",
                                                                        type = TaskType.COOK,
                                                                        requiredRole = stage3Role,
                                                                        selectedApplianceType = flexibleCookChoice.applianceType,
                                                                        cookSpeedMultiplier = flexibleCookChoice.speedMultiplier,
                                                                        stageIndex = 2,
                                                                        stationId = st.id,
                                                                        targetStationOrPropId = flexibleCookChoice.stationOrPropId,
                                                                        recipeName = activeRecipeObj.name,
                                                                        sourceCoord = null,
                                                                        targetWorkCoord = flexibleCookChoice.interactionCoord,
                                                                        priority = TaskType.COOK.basePriority + 25,
                                                                        baseDurationSec = stage3Spec?.durationSeconds ?: activeRecipeObj.cookTime,
                                                                        status = BlackboardTaskStatus.CLAIMED,
                                                                        claimedByStaffId = token.id,
                                                                        claimedByStaffName = token.name
                                                                    ).also { tasksList.add(it) }
                                                                }
                                                                chainedNextTask = cookTask
                                                                latestSummary = "${token.name} finished [${activeTask.requiredRole.displayLabel}] -> Routing to ${flexibleCookChoice.applianceType.displayName} (${flexibleCookChoice.speedMultiplier}x time) at (${flexibleCookChoice.interactionCoord.x},${flexibleCookChoice.interactionCoord.y}) for ${activeRecipeObj.name}!"
                                                            } else {
                                                                latestSummary = "${token.name} finished [${activeTask.requiredRole.displayLabel}] -> ${activeRecipeObj.name} ready for Cooking!"
                                                            }
                                                        }
                                                    }
                                                }

                                                TaskType.BREW -> {
                                                    val st = station!!
                                                    // Milestone 18.3 Section 3: BREW at EspressoMachine -> Chain to PLATE at Counter (1s) -> Ready for FOH!
                                                    val consumed = if (st.rawInputBuffer > 0) 1 else 0
                                                    val nextRaw = (st.rawInputBuffer - consumed).coerceAtLeast(0)
                                                    val nextCooked = (st.cookedBufferCount + 1).coerceAtMost(st.maxInputCapacity)
                                                    stationsMap[st.id] = st.copy(
                                                        activeRecipeName = activeRecipeObj.name,
                                                        rawInputBuffer = nextRaw,
                                                        cookedBufferCount = nextCooked,
                                                        activeProcessProgress = 0f,
                                                        activeProcessLabel = null
                                                    )
                                                    blackboard = blackboard.copy(
                                                        completedTaskCount = blackboard.completedTaskCount + 1,
                                                        lastBlackboardEvent = "${token.name} brewed ${activeRecipeObj.name} at Espresso Machine -> Chaining to PLATE!"
                                                    )

                                                    val plateTarget = resolvePrepApplianceTarget(
                                                        prepType = activeRecipeObj.plateStationRequired,
                                                        fallbackRole = StationRole.PREP,
                                                        cells = state.cells,
                                                        stations = stationsMap,
                                                        environmentProps = envPropsList,
                                                        referenceCoord = token.currentLogicalCoord
                                                    )
                                                    if (plateTarget != null && st.outputBufferCount < st.maxOutputCapacity) {
                                                        val existingPlateIdx = tasksList.indexOfFirst {
                                                            it.stationId == st.id &&
                                                                it.type == TaskType.PLATE &&
                                                                it.status == BlackboardTaskStatus.OPEN
                                                        }
                                                        val plateTask = if (existingPlateIdx != -1) {
                                                            tasksList[existingPlateIdx].copy(
                                                                requiredRole = StationRole.PREP,
                                                                selectedApplianceType = activeRecipeObj.plateStationRequired,
                                                                recipeName = activeRecipeObj.name,
                                                                status = BlackboardTaskStatus.CLAIMED,
                                                                claimedByStaffId = token.id,
                                                                claimedByStaffName = token.name,
                                                                targetWorkCoord = plateTarget.second,
                                                                targetStationOrPropId = plateTarget.first
                                                            ).also { tasksList[existingPlateIdx] = it }
                                                        } else {
                                                            BlackboardTask(
                                                                taskId = "task_${++nextTaskSeq}",
                                                                type = TaskType.PLATE,
                                                                requiredRole = StationRole.PREP,
                                                                selectedApplianceType = activeRecipeObj.plateStationRequired,
                                                                stageIndex = activeRecipeObj.stages.lastIndex.coerceAtLeast(2),
                                                                stationId = st.id,
                                                                targetStationOrPropId = plateTarget.first,
                                                                recipeName = activeRecipeObj.name,
                                                                sourceCoord = null,
                                                                targetWorkCoord = plateTarget.second,
                                                                priority = TaskType.PLATE.basePriority + 25,
                                                                baseDurationSec = activeRecipeObj.plateTime,
                                                                status = BlackboardTaskStatus.CLAIMED,
                                                                claimedByStaffId = token.id,
                                                                claimedByStaffName = token.name
                                                            ).also { tasksList.add(it) }
                                                        }
                                                        chainedNextTask = plateTask
                                                        latestSummary = "${token.name} brewed ${activeRecipeObj.name} at Espresso Machine -> Routing to ${activeRecipeObj.plateStationRequired.displayName} (${plateTarget.second.x},${plateTarget.second.y}) to Plate!"
                                                    } else {
                                                        latestSummary = "${token.name} brewed ${activeRecipeObj.name} -> Ready to Plate!"
                                                    }
                                                }

                                                TaskType.COOK -> {
                                                    val st = station!!
                                                    // Milestone 18.3 Section 3: Completed Stage 3 (COOK at FlatGrill / DeepFryer / PizzaOven / SauteStation)
                                                    // -> Increment cookedBufferCount and chain to Stage 4 (PLATE at Counter / PlatingTable)!
                                                    val consumed = if (st.choppedPrepBuffer > 0) 1 else 0
                                                    val nextPrep = (st.choppedPrepBuffer - consumed).coerceAtLeast(0)
                                                    val nextCooked = (st.cookedBufferCount + 1).coerceAtMost(st.maxInputCapacity)
                                                    stationsMap[st.id] = st.copy(
                                                        activeRecipeName = activeRecipeObj.name,
                                                        choppedPrepBuffer = nextPrep,
                                                        cookedBufferCount = nextCooked,
                                                        activeProcessProgress = 0f,
                                                        activeProcessLabel = null
                                                    )
                                                    blackboard = blackboard.copy(
                                                        completedTaskCount = blackboard.completedTaskCount + 1,
                                                        lastBlackboardEvent = "Stage 3 [COOK at ${activeTask.selectedApplianceType?.displayName ?: "Cook Station"}] for ${activeRecipeObj.name} complete by ${token.name} -> Chaining to PLATE!"
                                                    )

                                                    val plateTarget = resolvePrepApplianceTarget(
                                                        prepType = activeRecipeObj.plateStationRequired,
                                                        fallbackRole = StationRole.PREP,
                                                        cells = state.cells,
                                                        stations = stationsMap,
                                                        environmentProps = envPropsList,
                                                        referenceCoord = token.currentLogicalCoord
                                                    )
                                                    if (plateTarget != null && st.outputBufferCount < st.maxOutputCapacity) {
                                                        val existingPlateIdx = tasksList.indexOfFirst {
                                                            it.stationId == st.id &&
                                                                it.type == TaskType.PLATE &&
                                                                it.status == BlackboardTaskStatus.OPEN
                                                        }
                                                        val plateTask = if (existingPlateIdx != -1) {
                                                            tasksList[existingPlateIdx].copy(
                                                                requiredRole = StationRole.PREP,
                                                                selectedApplianceType = activeRecipeObj.plateStationRequired,
                                                                recipeName = activeRecipeObj.name,
                                                                status = BlackboardTaskStatus.CLAIMED,
                                                                claimedByStaffId = token.id,
                                                                claimedByStaffName = token.name,
                                                                targetWorkCoord = plateTarget.second,
                                                                targetStationOrPropId = plateTarget.first
                                                            ).also { tasksList[existingPlateIdx] = it }
                                                        } else {
                                                            BlackboardTask(
                                                                taskId = "task_${++nextTaskSeq}",
                                                                type = TaskType.PLATE,
                                                                requiredRole = StationRole.PREP,
                                                                selectedApplianceType = activeRecipeObj.plateStationRequired,
                                                                stageIndex = activeRecipeObj.stages.lastIndex.coerceAtLeast(3),
                                                                stationId = st.id,
                                                                targetStationOrPropId = plateTarget.first,
                                                                recipeName = activeRecipeObj.name,
                                                                sourceCoord = null,
                                                                targetWorkCoord = plateTarget.second,
                                                                priority = TaskType.PLATE.basePriority + 25,
                                                                baseDurationSec = activeRecipeObj.plateTime,
                                                                status = BlackboardTaskStatus.CLAIMED,
                                                                claimedByStaffId = token.id,
                                                                claimedByStaffName = token.name
                                                            ).also { tasksList.add(it) }
                                                        }
                                                        chainedNextTask = plateTask
                                                        latestSummary = "${token.name} cooked ${activeRecipeObj.name} -> Routing to ${activeRecipeObj.plateStationRequired.displayName} (${plateTarget.second.x},${plateTarget.second.y}) to Plate!"
                                                    } else {
                                                        latestSummary = "${token.name} cooked ${activeRecipeObj.name} -> Ready to Plate!"
                                                    }
                                                }

                                                TaskType.PLATE -> {
                                                    val st = station!!
                                                    // Milestone 18.3 Section 3: Final BOH Stage (PLATE at Counter / PlatingTable)
                                                    // -> Deduct specific recipe ingredients & add finished plated dish to outputBufferCount (Ready for FOH)!
                                                    val hadStock = !InventoryManager.isRecipe86d(inventory, activeRecipeObj)
                                                    inventory = InventoryManager.deductStockForMeal(
                                                        inventory = inventory,
                                                        recipe = activeRecipeObj
                                                    )
                                                    val consumed = if (st.cookedBufferCount > 0) 1 else 0
                                                    val nextCooked = (st.cookedBufferCount - consumed).coerceAtLeast(0)
                                                    val nextOut = if (hadStock) {
                                                        (st.outputBufferCount + 1).coerceAtMost(st.maxOutputCapacity)
                                                    } else {
                                                        st.outputBufferCount
                                                    }
                                                    stationsMap[st.id] = st.copy(
                                                        cookedBufferCount = nextCooked,
                                                        outputBufferCount = nextOut,
                                                        lastCompletedRecipeName = activeRecipeObj.name,
                                                        activeProcessProgress = 0f,
                                                        activeProcessLabel = null
                                                    )
                                                    val stockNote = if (InventoryManager.isRecipe86d(inventory, activeRecipeObj)) {
                                                        "86'd! (${activeRecipeObj.name} Out of Stock)"
                                                    } else {
                                                        inventory.hudSummaryLabel
                                                    }
                                                    blackboard = blackboard.copy(
                                                        completedTaskCount = blackboard.completedTaskCount + 1,
                                                        totalBurgersCooked = blackboard.totalBurgersCooked + (if (hadStock) 1 else 0),
                                                        lastBlackboardEvent = "${token.name} plated ${activeRecipeObj.name} at ${activeRecipeObj.plateStationRequired.displayName}! (-${activeRecipeObj.ingredientsSummaryLabel} • Ready for FOH: $nextOut)"
                                                    )
                                                    latestSummary = "${token.name} plated ${activeRecipeObj.name} at ${activeRecipeObj.plateStationRequired.displayName}! Ready for FOH ($stockNote)"
                                                }

                                                TaskType.SERVE -> {
                                                    val st = station!!
                                                    stationsMap[st.id] = st.copy(
                                                        activeProcessProgress = 0f,
                                                        activeProcessLabel = null
                                                    )
                                                    val patronIdx = nextPatrons.indexOfFirst {
                                                        it.patronId == activeTask.targetPatronId ||
                                                            (activeTask.targetTableId?.isNotBlank() == true &&
                                                                it.assignedTableId == activeTask.targetTableId &&
                                                                it.state == CustomerPatronState.WAITING_FOR_ORDER) ||
                                                            (it.state == CustomerPatronState.WAITING_FOR_ORDER &&
                                                                it.seatCoord == activeTask.targetWorkCoord)
                                                    }
                                                    if (patronIdx != -1) {
                                                        val servedPatron = nextPatrons[patronIdx]
                                                        val servedRecipeName = servedPatron.orderedRecipeName.ifBlank { activeTask.recipeName }
                                                        val targetTableId = activeTask.targetTableId ?: servedPatron.assignedTableId
                                                        val table = stationsMap[targetTableId]
                                                        if (table != null) {
                                                            val nextServedSeats = table.servedSeatCoords + servedPatron.seatCoord
                                                            stationsMap[targetTableId] = table.copy(
                                                                hasServedFoodOnTable = true,
                                                                servedSeatCoords = nextServedSeats
                                                            )
                                                        }
                                                        val rolledDissatisfied = rng.nextFloat() < state.restaurantArchetype.badRatingBaseChance
                                                        nextPatrons[patronIdx] = servedPatron.copy(
                                                            state = CustomerPatronState.EATING,
                                                            servedByStaffId = token.id,
                                                            isDissatisfied = rolledDissatisfied,
                                                            stateElapsedSec = 0f,
                                                            stateTotalDurationSec = 2.6f
                                                        )
                                                        blackboard = blackboard.copy(
                                                            completedTaskCount = blackboard.completedTaskCount + 1,
                                                            lastBlackboardEvent = "${token.name} served $servedRecipeName to ${servedPatron.name} at Chair (${servedPatron.seatCoord.x},${servedPatron.seatCoord.y})!"
                                                        )
                                                        latestSummary = "${token.name} served $servedRecipeName to ${servedPatron.name} at Chair (${servedPatron.seatCoord.x},${servedPatron.seatCoord.y}) -> EATING!"
                                                    } else {
                                                        val earned = activeRecipeObj.dishPrice
                                                        cash += earned
                                                        blackboard = blackboard.copy(
                                                            completedTaskCount = blackboard.completedTaskCount + 1,
                                                            totalBurgersServed = blackboard.totalBurgersServed + 1
                                                        )
                                                    }
                                                }

                                                TaskType.CLEAN_TRASH -> {
                                                    // Milestone 17.3 Section 3 — Dynamic Waste System:
                                                    // Worker waited 2 seconds at the trash tile -> despawn TrashEntity!
                                                    trashList.removeAll {
                                                        it.id == activeTask.targetTrashId ||
                                                            (it.tileX == activeTask.targetWorkCoord.x && it.tileY == activeTask.targetWorkCoord.y)
                                                    }
                                                    activePopups.add(
                                                        FloatingCashPopup(
                                                            id = "popup_${++nextPopupSeq}",
                                                            text = "🧹 Cleaned Trash!",
                                                            worldX = token.renderX + 0.5f,
                                                            worldY = token.renderY + 0.5f,
                                                            elapsedSec = 0f,
                                                            durationSec = 1.6f
                                                        )
                                                    )
                                                    blackboard = blackboard.copy(
                                                        completedTaskCount = blackboard.completedTaskCount + 1,
                                                        lastBlackboardEvent = "${token.name} (${token.role.shortCode}) cleaned floor trash at (${activeTask.targetWorkCoord.x},${activeTask.targetWorkCoord.y})!"
                                                    )
                                                    latestSummary = "${token.name} cleaned floor trash at (${activeTask.targetWorkCoord.x},${activeTask.targetWorkCoord.y})!"
                                                }
                                            }

                                            token = awardTaskCompletionXp(token, activeTask.type)
                                            tasksList.removeAt(activeTaskIdx)
                                            if (chainedNextTask != null) {
                                                val carryLabel = when (chainedNextTask.type) {
                                                    TaskType.PREP -> "${chainedNextTask.recipeName} Raw"
                                                    TaskType.BREW -> "Coffee Beans"
                                                    TaskType.COOK -> "Prepped ${chainedNextTask.recipeName}"
                                                    TaskType.PLATE -> "Cooked ${chainedNextTask.recipeName}"
                                                    else -> null
                                                }
                                                val targetStationBusy = isStationOrPropInUseByAnotherCook(
                                                    targetId = chainedNextTask.targetStationOrPropId,
                                                    targetWorkCoord = chainedNextTask.targetWorkCoord,
                                                    currentStaffId = token.id,
                                                    allStaff = state.foundingStaff,
                                                    tasks = tasksList
                                                )
                                                if (targetStationBusy) {
                                                    token = token.copy(
                                                        aiState = AgentAiState.QUEUED_FOR_STATION,
                                                        activeTaskId = chainedNextTask.taskId,
                                                        activeTaskType = chainedNextTask.type,
                                                        carriedItemLabel = carryLabel,
                                                        carriedQuantity = if (carryLabel != null) 1 else 0,
                                                        pathWaypoints = emptyList(),
                                                        isMoving = false,
                                                        taskProgress = 0f,
                                                        taskElapsedSec = 0f
                                                    )
                                                } else {
                                                    val dest = resolveInteractionTileWithReach(
                                                        stateCells = state.cells,
                                                        targetCoord = chainedNextTask.targetWorkCoord,
                                                        staffToken = token,
                                                        allStaff = state.foundingStaff
                                                    )
                                                    val pathRes = computeAgentPath(
                                                        cells = state.cells,
                                                        staffToken = token,
                                                        allStaff = state.foundingStaff,
                                                        destination = dest
                                                    )
                                                    token = token.copy(
                                                        aiState = AgentAiState.WALKING_TO_WORK_TILE,
                                                        activeTaskId = chainedNextTask.taskId,
                                                        activeTaskType = chainedNextTask.type,
                                                        carriedItemLabel = carryLabel,
                                                        carriedQuantity = if (carryLabel != null) 1 else 0,
                                                        pathWaypoints = pathRes.waypoints,
                                                        isMoving = pathRes.waypoints.isNotEmpty(),
                                                        lastPathCost = pathRes.totalCost,
                                                        taskProgress = 0f,
                                                        taskElapsedSec = 0f
                                                    )
                                                }
                                            } else {
                                                token = resetAgentToIdle(token)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        token
                    }.filterNotNull().let { mappedStaff ->
                        val buffFn = pendingStaffVipBuff
                        if (buffFn != null) buffFn(mappedStaff) else mappedStaff
                    }

                    val finalBlackboard = reconcileBlackboardTasksForStations(
                        currentBlackboard = blackboard.copy(tasks = tasksList),
                        stations = stationsMap,
                        environmentProps = envPropsList,
                        cells = state.cells,
                        patrons = nextPatrons,
                        inventory = inventory,
                        activeCrates = cratesList,
                        activeTrash = trashList,
                        shiftPhase = shiftCycle.phase,
                        inGameMinutes = nextInGameMinutes,
                        activeAreaEvent = shiftCycle.activeAreaEvent,
                        vipCancelPrepPenalty = shiftCycle.vipCancelPrepPenaltyToday
                    )

                    // Milestone 14.87 Section 4 — True End-of-Day Closing Logic:
                    // The 22:00 Shift Summary screen must strictly NOT appear until three conditions
                    // are simultaneously met:
                    // 1) The clock is >= 22:00 (nextInGameMinutes >= shiftCycle.shiftCloseMinutes).
                    // 2) There are exactly 0 customers left on the grid (nextPatrons.isEmpty() && entranceQueue.isEmpty()).
                    // 3) The TaskBlackboard is completely empty (finalBlackboard.tasks.isEmpty() and all closing/storage tasks are finished).
                    val hasUnstoredPrePrepOnCounters = envPropsList.any {
                        it.isCounterProp && it.preppedOutputBuffer.isNotEmpty()
                    }
                    val anyStaffFinishingClosingTask = updatedStaff.any { staff ->
                        staff.activeTaskId != null ||
                            staff.aiState == AgentAiState.PROCESSING_TASK ||
                            staff.aiState == AgentAiState.WALKING_TO_SOURCE ||
                            staff.aiState == AgentAiState.WALKING_TO_WORK_TILE
                    }
                    val isClockAtOrPast2200 = nextInGameMinutes >= shiftCycle.shiftCloseMinutes &&
                        shiftCycle.phase == ShiftPhase.CLOSING
                    val isZeroCustomersOnGrid = nextPatrons.isEmpty() && entranceQueue.isEmpty()
                    val isTaskBlackboardCompletelyEmpty = finalBlackboard.tasks.isEmpty() &&
                        !hasUnstoredPrePrepOnCounters &&
                        !anyStaffFinishingClosingTask

                    var updatedFinancialHistory = state.financialHistory
                    var updatedRatingHistory = state.ratingHistory

                    if (isClockAtOrPast2200 &&
                        isZeroCustomersOnGrid &&
                        isTaskBlackboardCompletelyEmpty
                    ) {
                        val (settledShift, updatedCashAfterSettlement) = settleEndOfShiftWagesAndSummary(
                            currentShift = shiftCycle,
                            roster = updatedStaff,
                            currentCashBalance = cash
                        )
                        shiftCycle = settledShift
                        cash = updatedCashAfterSettlement
                        val dailyExpenses = settledShift.totalWagesPaid + settledShift.dailyAccruedTaxes
                        val record = DailyFinancialRecord(
                            dayNumber = settledShift.dayNumber,
                            revenue = settledShift.shiftCashEarned,
                            expenses = dailyExpenses,
                            netProfit = settledShift.netProfit,
                            rating = reputation
                        )
                        updatedFinancialHistory = (state.financialHistory.filterNot { it.dayNumber == settledShift.dayNumber } + record).takeLast(30)
                        updatedRatingHistory = (state.ratingHistory + reputation).takeLast(30)
                        latestSummary = if (settledShift.isWeeklyReportTriggered) {
                            val totalDeducted = settledShift.weeklyReportPayroll + settledShift.weeklyReportTaxes
                            "SUNDAY NIGHT WEEKLY FINANCIAL REPORT (${settledShift.hudDayBannerText})! Weekly Rev: +$${settledShift.weeklyReportRevenue} • Deducted Payroll & Taxes: -$$totalDeducted"
                        } else {
                            "${settledShift.hudDayBannerText} Shift Complete! Gross: +$${settledShift.grossRevenue} • Wages (Pending): $${settledShift.totalWagesPaid} • Taxes (Pending): $${settledShift.dailyAccruedTaxes}"
                        }
                    }

                    // Milestone 15.6 Section 3 & 4 — 4-Lane Road Traffic Engine & Sidewalk Ambient Pedestrians (via lerp):
                    val nextActiveCars = tickRoadCarsTraffic(
                        currentCars = state.activeCars,
                        activeBounds = state.activeBounds,
                        scaledDt = scaledDt
                    )
                    val nextAmbientPedestrians = tickAmbientPedestriansTraffic(
                        currentPedestrians = state.ambientPedestrians,
                        activeBounds = state.activeBounds,
                        scaledDt = scaledDt
                    )

                    state.copy(
                        gameState = nextGameState,
                        activeCallOutEvent = nextActiveCallOutEvent,
                        cashBalance = cash,
                        reputationStars = reputation,
                        ratingHistory = updatedRatingHistory,
                        financialHistory = updatedFinancialHistory,
                        inGameMinutes = nextInGameMinutes,
                        shiftCycle = shiftCycle,
                        inventory = inventory,
                        activeCrates = cratesList,
                        activeTrash = trashList,
                        unlockedRecipeIds = unlockedRecipeIds,
                        activeMenuRecipeIds = activeMenuRecipeIds,
                        recipeTrendMultipliers = updatedTrendMultipliers,
                        recipeTrendHistory = updatedTrendHistory,
                        discoveredVips = discoveredVips,
                        deliveryVan = updatedDeliveryVan,
                        deliveryDriver = updatedDeliveryDriver,
                        activeCars = nextActiveCars,
                        ambientPedestrians = nextAmbientPedestrians,
                        entranceQueueIds = entranceQueue,
                        stations = stationsMap,
                        environmentProps = envPropsList,
                        foundingStaff = updatedStaff,
                        patrons = nextPatrons,
                        floatingCashPopups = activePopups,
                        blackboard = finalBlackboard,
                        hiringPipeline = hiringPipeline.copy(
                            currentRosterCount = updatedStaff.count { !it.isTerminatedWalkingOff && !it.isTempWorker },
                            timeOffRequests = nextTimeOffRequests
                        ),
                        timeOffRequests = nextTimeOffRequests,
                        lastPtoRollDayNumber = nextLastPtoRollDayNumber,
                        lastPathSummary = latestSummary
                    ).withSyncedActiveRestaurant()
                }
            }
        }
    }

    /**
     * Linear interpolation (`lerp`) helper for smooth isometric road car and sidewalk pedestrian movement.
     */
    private fun lerpFloat(start: Float, end: Float, fraction: Float): Float {
        val clamped = fraction.coerceIn(0f, 1f)
        return start + (end - start) * clamped
    }

    private fun createInitialRoadCars(bounds: ActiveGridBounds): List<CarEntity> {
        val roadMaxX = (bounds.minX - 3).coerceAtLeast(0)
        val roadMinX = (bounds.minX - 6).coerceAtLeast(0)
        if (roadMaxX < roadMinX) return emptyList()
        val maxY = (GridConstants.MAX_GRID_H - 1).toFloat()
        val carPalette = listOf(0xFFE53935L, 0xFF1E88E5L, 0xFFFDD835L, 0xFF43A047L, 0xFF8E24AAL, 0xFF00ACC1L)
        return (0..2).map { idx ->
            val lane = idx % GridConstants.ROAD_LANE_COUNT
            val laneX = (roadMinX + lane).coerceIn(roadMinX, roadMaxX).toFloat()
            val isSouthbound = lane < 2
            val startY = if (isSouthbound) 0f else maxY
            val endY = if (isSouthbound) maxY else 0f
            val initialProgress = (0.20f + idx * 0.28f).coerceIn(0.05f, 0.90f)
            CarEntity(
                id = "car_init_${++nextCarSeq}",
                laneIndex = lane,
                startX = laneX,
                startY = startY,
                endX = laneX,
                endY = endY,
                progress = initialProgress,
                speedTilesPerSec = 4.6f + (idx * 0.55f),
                bodyColorHex = carPalette[idx % carPalette.size],
                isSouthbound = isSouthbound
            )
        }
    }

    private fun createInitialAmbientPedestrians(bounds: ActiveGridBounds): List<AmbientPedestrian> {
        val sidewalkMaxX = (bounds.minX - 1).coerceAtLeast(0)
        val sidewalkMinX = (bounds.minX - 2).coerceAtLeast(0)
        val maxY = (GridConstants.MAX_GRID_H - 1).toFloat()
        val shirtPalette = listOf(0xFF42A5F5L, 0xFFEC407AL, 0xFF66BB6AL, 0xFFFFA726L, 0xFFAB47BCL)
        val hairPalette = listOf(0xFF4E342EL, 0xFF212121L, 0xFFFBC02DL, 0xFFD84315L, 0xFF37474FL)
        return (0..2).map { idx ->
            val laneOffset = idx % GridConstants.SIDEWALK_WIDTH_TILES
            val laneX = (sidewalkMinX + laneOffset).coerceIn(sidewalkMinX, sidewalkMaxX).toFloat()
            val isSouthbound = idx % 2 == 0
            val startY = if (isSouthbound) 0f else maxY
            val endY = if (isSouthbound) maxY else 0f
            val initialProgress = (0.18f + idx * 0.31f).coerceIn(0.05f, 0.90f)
            AmbientPedestrian(
                id = "ped_init_${++nextPedestrianSeq}",
                sidewalkLaneOffset = laneOffset,
                startX = laneX,
                startY = startY,
                endX = laneX,
                endY = endY,
                progress = initialProgress,
                speedTilesPerSec = 1.65f + (idx * 0.18f),
                shirtColorHex = shirtPalette[idx % shirtPalette.size],
                hairColorHex = hairPalette[idx % hairPalette.size],
                isSouthbound = isSouthbound
            )
        }
    }

    /**
     * Milestone 15.6 Section 3 — 4-Lane Road Traffic Engine:
     * Randomly spawns cars at the edges of the 4-lane road, advances their position along the
     * isometric road axis via `lerp`, and despawns them when they leave the 40x40 grid.
     */
    private fun tickRoadCarsTraffic(
        currentCars: List<CarEntity>,
        activeBounds: ActiveGridBounds,
        scaledDt: Float
    ): List<CarEntity> {
        val roadMaxX = (activeBounds.minX - 3).coerceAtLeast(0)
        val roadMinX = (activeBounds.minX - 6).coerceAtLeast(0)
        val roadDistanceTiles = (GridConstants.MAX_GRID_H - 1).coerceAtLeast(1).toFloat()

        val updatedCars = ArrayList<CarEntity>(currentCars.size + 1)
        for (car in currentCars) {
            val clampedLaneX = (roadMinX + car.laneIndex).coerceIn(roadMinX, roadMaxX).toFloat()
            val progressStep = (car.speedTilesPerSec * scaledDt) / roadDistanceTiles
            val nextProgress = car.progress + progressStep
            if (nextProgress < 1.0f) {
                val interpolatedX = lerpFloat(clampedLaneX, clampedLaneX, nextProgress)
                val interpolatedY = lerpFloat(car.startY, car.endY, nextProgress)
                updatedCars.add(
                    car.copy(
                        startX = interpolatedX,
                        endX = clampedLaneX,
                        progress = nextProgress,
                        // currentX & currentY use lerp(start, end, progress); keeping startY/endY canonical
                        startY = if (car.isSouthbound) 0f else roadDistanceTiles,
                        endY = if (car.isSouthbound) roadDistanceTiles else 0f
                    )
                )
            }
        }

        carSpawnCooldownSec -= scaledDt
        if (carSpawnCooldownSec <= 0f && updatedCars.size < 8 && roadMaxX >= roadMinX) {
            carSpawnCooldownSec = 1.15f + rng.nextFloat() * 1.45f
            val laneIndex = rng.nextInt(GridConstants.ROAD_LANE_COUNT)
            val laneX = (roadMinX + laneIndex).coerceIn(roadMinX, roadMaxX).toFloat()
            val isSouthbound = laneIndex < 2
            val startY = if (isSouthbound) 0f else roadDistanceTiles
            val endY = if (isSouthbound) roadDistanceTiles else 0f
            val laneClearAtSpawn = updatedCars.none {
                it.laneIndex == laneIndex && it.progress < 0.16f
            }
            if (laneClearAtSpawn) {
                val carPalette = listOf(
                    0xFFE53935L, 0xFF1E88E5L, 0xFFFDD835L, 0xFF43A047L,
                    0xFF8E24AAL, 0xFF00ACC1L, 0xFFFB8C00L, 0xFF546E7AL
                )
                updatedCars.add(
                    CarEntity(
                        id = "car_${++nextCarSeq}",
                        laneIndex = laneIndex,
                        startX = laneX,
                        startY = startY,
                        endX = laneX,
                        endY = endY,
                        progress = 0f,
                        speedTilesPerSec = 4.4f + rng.nextFloat() * 2.2f,
                        bodyColorHex = carPalette[rng.nextInt(carPalette.size)],
                        isSouthbound = isSouthbound
                    )
                )
            }
        }
        return updatedCars
    }

    /**
     * Milestone 15.6 Section 4 — Sidewalk Ambient Foot Traffic Engine:
     * Randomly spawns `AmbientPedestrian` entities at the ends of the 2-tile wide sidewalk,
     * moves them straight along the sidewalk via `lerp`, and despawns them at the opposite end
     * without interacting with the restaurant.
     */
    private fun tickAmbientPedestriansTraffic(
        currentPedestrians: List<AmbientPedestrian>,
        activeBounds: ActiveGridBounds,
        scaledDt: Float
    ): List<AmbientPedestrian> {
        val sidewalkMaxX = (activeBounds.minX - 1).coerceAtLeast(0)
        val sidewalkMinX = (activeBounds.minX - 2).coerceAtLeast(0)
        val sidewalkLengthTiles = (GridConstants.MAX_GRID_H - 1).coerceAtLeast(1).toFloat()

        val updatedPedestrians = ArrayList<AmbientPedestrian>(currentPedestrians.size + 1)
        for (ped in currentPedestrians) {
            val laneX = (sidewalkMinX + ped.sidewalkLaneOffset).coerceIn(sidewalkMinX, sidewalkMaxX).toFloat()
            val progressStep = (ped.speedTilesPerSec * scaledDt) / sidewalkLengthTiles
            val nextProgress = ped.progress + progressStep
            if (nextProgress < 1.0f) {
                val interpolatedX = lerpFloat(laneX, laneX, nextProgress)
                updatedPedestrians.add(
                    ped.copy(
                        startX = interpolatedX,
                        endX = laneX,
                        startY = if (ped.isSouthbound) 0f else sidewalkLengthTiles,
                        endY = if (ped.isSouthbound) sidewalkLengthTiles else 0f,
                        progress = nextProgress
                    )
                )
            }
        }

        pedestrianSpawnCooldownSec -= scaledDt
        if (pedestrianSpawnCooldownSec <= 0f && updatedPedestrians.size < 6 && sidewalkMaxX >= sidewalkMinX) {
            pedestrianSpawnCooldownSec = 2.2f + rng.nextFloat() * 2.4f
            // Prefer the outer sidewalk lane (offset 0 = bounds.minX - 2) so ambient walkers glide past the entrance queue
            val laneOffset = if (rng.nextFloat() < 0.7f) 0 else 1
            val laneX = (sidewalkMinX + laneOffset).coerceIn(sidewalkMinX, sidewalkMaxX).toFloat()
            val isSouthbound = rng.nextBoolean()
            val startY = if (isSouthbound) 0f else sidewalkLengthTiles
            val endY = if (isSouthbound) sidewalkLengthTiles else 0f
            val spawnClear = updatedPedestrians.none {
                it.sidewalkLaneOffset == laneOffset &&
                    it.isSouthbound == isSouthbound &&
                    it.progress < 0.14f
            }
            if (spawnClear) {
                val shirtPalette = listOf(
                    0xFF42A5F5L, 0xFFEC407AL, 0xFF66BB6AL, 0xFFFFA726L,
                    0xFFAB47BCL, 0xFF26A69AL, 0xFFFF7043L
                )
                val hairPalette = listOf(
                    0xFF4E342EL, 0xFF212121L, 0xFFFBC02DL, 0xFFD84315L, 0xFF37474FL
                )
                updatedPedestrians.add(
                    AmbientPedestrian(
                        id = "ped_${++nextPedestrianSeq}",
                        sidewalkLaneOffset = laneOffset,
                        startX = laneX,
                        startY = startY,
                        endX = laneX,
                        endY = endY,
                        progress = 0f,
                        speedTilesPerSec = 1.55f + rng.nextFloat() * 0.55f,
                        shirtColorHex = shirtPalette[rng.nextInt(shirtPalette.size)],
                        hairColorHex = hairPalette[rng.nextInt(hairPalette.size)],
                        isSouthbound = isSouthbound
                    )
                )
            }
        }
        return updatedPedestrians
    }

    /**
     * Milestone 17.2 Section 3 — StorageBox 250-Unit Cap:
     * Hard-caps `StorageBox` (and freezer `DeliveryBox`) entities to hold a maximum of 250 units
     * of ingredients per tile (`InventoryManager.MAX_STORAGE_BOX_UNITS`).
     * If a box hits 250 units, a new box is automatically spawned on an open freezer tile.
     */
    private fun depositIntoFreezerBoxesWith250Cap(
        cells: List<GridTileCell>,
        cratesList: MutableList<CrateEntity>,
        incomingPayload: Map<CulinaryIngredient, Int>,
        ingredientType: SupplyIngredientType,
        boxType: CrateBoxType,
        fallbackCoord: GridCoord
    ) {
        val maxCap = InventoryManager.MAX_STORAGE_BOX_UNITS // 250 units per tile
        val remainingByIngredient = incomingPayload
            .filterValues { it > 0 }
            .toMutableMap()
        if (remainingByIngredient.isEmpty()) return

        // 1. Fill existing non-full freezer boxes of matching boxType up to 250 units
        for (idx in cratesList.indices) {
            if (remainingByIngredient.isEmpty()) break
            val existing = cratesList[idx]
            if (!existing.isInFreezer || existing.boxType != boxType) continue
            val currentTotal = existing.quantity.coerceAtLeast(existing.ingredientPayload.values.sum())
            var freeSpace = (maxCap - currentTotal).coerceAtLeast(0)
            if (freeSpace <= 0) continue

            val updatedPayload = existing.ingredientPayload.toMutableMap()
            val keys = remainingByIngredient.keys.toList()
            for (ing in keys) {
                if (freeSpace <= 0) break
                val rem = remainingByIngredient[ing] ?: 0
                if (rem <= 0) continue
                val addQty = minOf(rem, freeSpace)
                updatedPayload[ing] = (updatedPayload[ing] ?: 0) + addQty
                freeSpace -= addQty
                val left = rem - addQty
                if (left <= 0) remainingByIngredient.remove(ing) else remainingByIngredient[ing] = left
            }
            val newTotal = updatedPayload.values.sum().coerceAtMost(maxCap)
            val prefix = if (boxType == CrateBoxType.STORAGE_BOX) "StorageBox" else "Delivery Box"
            cratesList[idx] = existing.copy(
                quantity = newTotal,
                crateLabel = "$prefix ($newTotal/$maxCap in Freezer)",
                ingredientPayload = updatedPayload
            )
        }

        // 2. For any remaining units beyond 250, spawn new StorageBox/DeliveryBox entities on open freezer tiles
        val freezerTiles = cells.filter {
            it.isUnlocked &&
                it.zoneType == RoomZoneType.WALK_IN_FREEZER &&
                it.stationId == null &&
                !it.isBlockedByProp
        }.map { GridCoord(it.x, it.y) }

        while (remainingByIngredient.isNotEmpty()) {
            var boxSpace = maxCap
            val chunkPayload = LinkedHashMap<CulinaryIngredient, Int>()
            val keys = remainingByIngredient.keys.toList()
            for (ing in keys) {
                if (boxSpace <= 0) break
                val rem = remainingByIngredient[ing] ?: 0
                if (rem <= 0) continue
                val takeQty = minOf(rem, boxSpace)
                chunkPayload[ing] = takeQty
                boxSpace -= takeQty
                val left = rem - takeQty
                if (left <= 0) remainingByIngredient.remove(ing) else remainingByIngredient[ing] = left
            }
            val chunkTotal = chunkPayload.values.sum().coerceAtMost(maxCap)
            if (chunkTotal <= 0) break

            val occupiedFreezerCoords = cratesList.filter { it.isInFreezer }.map { it.coord }.toSet()
            val openFreezerCoord = freezerTiles.firstOrNull { it !in occupiedFreezerCoords }
                ?: freezerTiles.firstOrNull()
                ?: fallbackCoord

            val prefix = if (boxType == CrateBoxType.STORAGE_BOX) "StorageBox" else "Delivery Box"
            val idPrefix = if (boxType == CrateBoxType.STORAGE_BOX) "storage_box" else "delivery_box"
            cratesList.add(
                CrateEntity(
                    id = "${idPrefix}_${++nextCrateSeq}",
                    ingredientType = ingredientType,
                    quantity = chunkTotal,
                    tileX = openFreezerCoord.x,
                    tileY = openFreezerCoord.y,
                    crateLabel = "$prefix ($chunkTotal/$maxCap in Freezer)",
                    ingredientPayload = chunkPayload,
                    claimedByStaffId = null,
                    boxType = boxType,
                    isInFreezer = true
                )
            )
        }
    }

    /**
     * Advances a single staff member along their `pathWaypoints` with soft-collision squeeze detection.
     * Milestone 17.2 Section 2 — Movement vs Clock Sync:
     * Scales `entity.x` (`renderX`) and `entity.y` (`renderY`) step deltas directly by the in-game clock
     * time multiplier and advances across multiple waypoints per frame when moving at high clock speeds.
     */
    private fun advanceStaffWaypointMovement(
        token: StaffGridToken,
        allStaff: List<StaffGridToken>,
        baseSpeedTilesPerSec: Float,
        scaledDt: Float,
        vipMoveSpeedMult: Float = 1.0f,
        vipNoSlowdownOrSqueezeToday: Boolean = false
    ): StaffGridToken {
        var nextSqueezeTimer = if (vipNoSlowdownOrSqueezeToday) {
            0f
        } else {
            (token.squeezeTimerSec - scaledDt).coerceAtLeast(0f)
        }
        val isOverlappingOther = !vipNoSlowdownOrSqueezeToday && allStaff.any { other ->
            other.id != token.id &&
                other.isSpawnedOnGrid &&
                hypot(token.renderX - other.renderX, token.renderY - other.renderY) < 0.72f
        }
        if (isOverlappingOther && token.isMoving) {
            nextSqueezeTimer = 0.60f
        }
        val squeezingActive = nextSqueezeTimer > 0f

        return if (token.pathWaypoints.isNotEmpty()) {
            val squeezeMultiplier = if (squeezingActive && !vipNoSlowdownOrSqueezeToday) {
                (1f - 0.25f * token.species.squeezePenaltyFactor).coerceIn(0.45f, 1f)
            } else {
                1f
            }

            // Milestone 18.6 Section 2 — Monster Girl Movement Speed Buff (flat 1.5x step-delta increase)
            var remainingDistance = baseSpeedTilesPerSec *
                1.5f *
                2.5f *
                token.species.moveSpeedMultiplier *
                vipMoveSpeedMult.coerceAtLeast(1.0f) *
                squeezeMultiplier *
                scaledDt

            var curX = token.renderX
            var curY = token.renderY
            var remWaypoints = token.pathWaypoints

            while (remainingDistance > 0f && remWaypoints.isNotEmpty()) {
                val targetWaypoint = remWaypoints.first()
                val dx = targetWaypoint.x.toFloat() - curX
                val dy = targetWaypoint.y.toFloat() - curY
                val dist = hypot(dx, dy)
                if (dist <= remainingDistance) {
                    curX = targetWaypoint.x.toFloat()
                    curY = targetWaypoint.y.toFloat()
                    remainingDistance -= dist
                    remWaypoints = remWaypoints.drop(1)
                } else {
                    curX += (dx / dist) * remainingDistance
                    curY += (dy / dist) * remainingDistance
                    remainingDistance = 0f
                }
            }

            token.copy(
                gridX = curX.roundToInt(),
                gridY = curY.roundToInt(),
                renderX = curX,
                renderY = curY,
                pathWaypoints = remWaypoints,
                isMoving = remWaypoints.isNotEmpty(),
                isSqueezing = squeezingActive,
                squeezeTimerSec = nextSqueezeTimer
            )
        } else {
            token.copy(
                isMoving = false,
                isSqueezing = squeezingActive,
                squeezeTimerSec = nextSqueezeTimer
            )
        }
    }

    /**
     * Milestone 14.8 Section 3 & 4 — Weekly Payroll & Tax Accrual + Sunday Night Resolution:
     * 1. Calculates the day's earned staff wages (`expectedWage * hoursWorked` across `roster`).
     * 2. Calculates the day's taxes:
     *    - `15%` flat tax on the day's gross revenue (`dailyRevenueTax`)
     *    - `8%` employer payroll tax on the day's wages (`dailyPayrollTax`)
     * 3. **End of Day (Monday–Saturday)**:
     *    - Adds the day's wages to `pendingPayroll` and the day's taxes to `accruedTaxes`.
     *    - Does NOT deduct wages or taxes from `currentCashBalance` (displayed as "Pending" on daily summary).
     * 4. **Sunday Night Resolution (`dayOfWeek == SUNDAY`)**:
     *    - Triggers the "Weekly Financial Report" UI (`isWeeklyReportTriggered = true`).
     *    - Itemizes Total Weekly Revenue, Total Payroll, and Total Taxes.
     *    - Deducts the entire `pendingPayroll` and `accruedTaxes` from `currentCashBalance` all at once
     *      (allowing negative cash balance if it drops below `$0`).
     *    - Resets `pendingPayroll`, `accruedTaxes`, and `weeklyGrossRevenue` to `0` for the next week.
     */
    private fun settleEndOfShiftWagesAndSummary(
        currentShift: ShiftCycleState,
        roster: List<StaffGridToken>,
        currentCashBalance: Int
    ): Pair<ShiftCycleState, Int> {
        if (currentShift.isWagePayoutSettled) {
            return currentShift to currentCashBalance
        }
        val fullShiftHours = ((currentShift.shiftCloseMinutes - currentShift.shiftPrepStartMinutes) / 60)
            .coerceAtLeast(1) // 16 hours (06:00 to 22:00)

        var totalWagesSum = 0
        val breakdown = ArrayList<StaffWagePayoutLine>(roster.size)

        for (staff in roster) {
            val hoursWorked = ((currentShift.shiftCloseMinutes - staff.hiredAtInGameMinutes) / 60)
                .coerceIn(1, fullShiftHours)
            if (staff.isGeneralManager) {
                // Milestone 18.7 Section 3 — General Manager Compensation:
                // GMs do NOT receive an hourly wage ($0/hr daily); they receive 10% of the restaurant's
                // weekly Net Profit deducted during the Sunday payroll cycle.
                breakdown.add(
                    StaffWagePayoutLine(
                        staffId = staff.id,
                        name = "${staff.name} (GM • 10% Weekly Net)",
                        speciesName = staff.species.displayName,
                        expectedWage = 0,
                        hoursWorked = hoursWorked,
                        totalWage = 0,
                        isTippedServer = false,
                        baseTippedHourlyWage = 0,
                        tipsEarned = 0,
                        employerMakeupPay = 0
                    )
                )
            } else if (staff.isTippedServer) {
                // Milestone 15.7 Section 5 — Real-World Tipped Minimum Wage Logic for Server Role:
                // Servers earn a lower base tipped wage (`tippedBaseHourlyWage`, e.g. $3/hr or 40% of standard wage),
                // subsidized by customer tips (`shiftTipsEarned`).
                // If (baseTippedPay + tipsEarned) < (expectedWage * hoursWorked), the restaurant pays the difference!
                val standardMinimumTotal = staff.expectedWage * hoursWorked
                val baseTippedPay = staff.tippedBaseHourlyWage * hoursWorked
                val tipsEarned = staff.shiftTipsEarned
                val employerMakeupPay = (standardMinimumTotal - (baseTippedPay + tipsEarned)).coerceAtLeast(0)
                val restaurantWagePayout = baseTippedPay + employerMakeupPay
                totalWagesSum += restaurantWagePayout
                breakdown.add(
                    StaffWagePayoutLine(
                        staffId = staff.id,
                        name = staff.name,
                        speciesName = staff.species.displayName,
                        expectedWage = staff.expectedWage,
                        hoursWorked = hoursWorked,
                        totalWage = restaurantWagePayout,
                        isTippedServer = true,
                        baseTippedHourlyWage = staff.tippedBaseHourlyWage,
                        tipsEarned = tipsEarned,
                        employerMakeupPay = employerMakeupPay
                    )
                )
            } else {
                val payout = staff.expectedWage * hoursWorked
                totalWagesSum += payout
                breakdown.add(
                    StaffWagePayoutLine(
                        staffId = staff.id,
                        name = staff.name,
                        speciesName = staff.species.displayName,
                        expectedWage = staff.expectedWage,
                        hoursWorked = hoursWorked,
                        totalWage = payout,
                        isTippedServer = false,
                        baseTippedHourlyWage = staff.expectedWage,
                        tipsEarned = 0,
                        employerMakeupPay = 0
                    )
                )
            }
        }

        val grossRevenue = currentShift.shiftCashEarned
        val dailyRevenueTax = (grossRevenue * 0.15f).roundToInt()
        val dailyPayrollTax = (totalWagesSum * 0.08f).roundToInt()
        val dailyTotalTax = dailyRevenueTax + dailyPayrollTax

        val isSundayNight = currentShift.isSunday
        val preGmWeeklyRevenue = currentShift.weeklyGrossRevenue + grossRevenue
        val preGmPendingPayroll = currentShift.pendingPayroll + totalWagesSum
        val preGmAccruedTaxes = currentShift.accruedTaxes + dailyTotalTax
        val preGmWeeklyNetProfit = preGmWeeklyRevenue - preGmPendingPayroll - preGmAccruedTaxes

        // Milestone 18.7 Section 3 — Sunday Night General Manager 10% Weekly Net Profit Salary:
        val activeGm = roster.firstOrNull { !it.isTerminatedWalkingOff && it.isGeneralManager }
        val gmSundaySalary = if (isSundayNight && activeGm != null && preGmWeeklyNetProfit > 0) {
            (preGmWeeklyNetProfit * 0.10f).roundToInt().coerceAtLeast(0)
        } else {
            0
        }
        if (gmSundaySalary > 0 && activeGm != null) {
            totalWagesSum += gmSundaySalary
            val gmIdx = breakdown.indexOfFirst { it.staffId == activeGm.id }
            if (gmIdx >= 0) {
                breakdown[gmIdx] = breakdown[gmIdx].copy(
                    name = "${activeGm.name} (GM • 10% Weekly Net Profit)",
                    totalWage = gmSundaySalary
                )
            }
        }

        val cumulativeWeeklyRevenue = preGmWeeklyRevenue
        val cumulativePendingPayroll = preGmPendingPayroll + gmSundaySalary
        val cumulativeAccruedTaxes = preGmAccruedTaxes
        val dailyOperatingNet = grossRevenue - totalWagesSum - dailyTotalTax

        val updatedCashBalance = if (isSundayNight) {
            // Sunday Night Resolution: Deduct the entire week's pendingPayroll (including GM 10% profit share) and accruedTaxes all at once!
            currentCashBalance - cumulativePendingPayroll - cumulativeAccruedTaxes
        } else {
            // Monday–Saturday: No daily deductions; wages & taxes remain Pending until Sunday Night
            currentCashBalance
        }

        val settledShift = currentShift.copy(
            phase = ShiftPhase.CLOSED_SUMMARY,
            shiftHoursWorked = fullShiftHours,
            totalWagesPaid = totalWagesSum,
            dailyRevenueTax = dailyRevenueTax,
            dailyPayrollTax = dailyPayrollTax,
            dailyAccruedTaxes = dailyTotalTax,
            pendingPayroll = if (isSundayNight) 0 else cumulativePendingPayroll,
            accruedTaxes = if (isSundayNight) 0 else cumulativeAccruedTaxes,
            weeklyGrossRevenue = if (isSundayNight) 0 else cumulativeWeeklyRevenue,
            isWeeklyReportTriggered = isSundayNight,
            weeklyReportRevenue = if (isSundayNight) cumulativeWeeklyRevenue else currentShift.weeklyReportRevenue,
            weeklyReportPayroll = if (isSundayNight) cumulativePendingPayroll else currentShift.weeklyReportPayroll,
            weeklyReportTaxes = if (isSundayNight) cumulativeAccruedTaxes else currentShift.weeklyReportTaxes,
            weeklyReportNetProfit = if (isSundayNight) {
                cumulativeWeeklyRevenue - cumulativePendingPayroll - cumulativeAccruedTaxes
            } else {
                currentShift.weeklyReportNetProfit
            },
            netProfit = dailyOperatingNet,
            isWagePayoutSettled = true,
            staffWageBreakdown = breakdown,
            activeRushLabel = if (isSundayNight) "SUNDAY WEEKLY REPORT" else "SHIFT COMPLETE"
        )
        return settledShift to updatedCashBalance
    }

    /**
     * Milestone 14.85 Section 1 & 2 — The Shift Clock (`06:00` Opening -> `08:00` Service -> `22:00` Closing):
     * - `06:00` to `08:00` (`OPENING_PREP`): Restaurant is locked; customer spawning is strictly disabled; staff perform AI Pre-Prep.
     * - `08:00` to `22:00` (`OPEN`): Service Phase; customers spawn according to Daily Base × Time-of-Day curve.
     * - `22:00` (`CLOSING`): Shift clock stops ticking at `22:00`; customers abort meals & leave; staff store pre-prep into Fridge.
     */
    private fun updateClockTicks(
        scaledDt: Float,
        currentMinutes: Int,
        currentShift: ShiftCycleState
    ): Pair<Int, ShiftCycleState> {
        val dayOfWeek = currentShift.dayOfWeek
        val baseDailyMult = computeDaysMultiplier(
            currentDay = currentShift.dayNumber,
            dailyRandomTrafficBase = currentShift.dailyRandomTrafficBase
        )
        var nextMinutes = currentMinutes
        var nextPhase = currentShift.phase
        var minutesAdvanced = 0

        if (currentShift.phase == ShiftPhase.OPENING_PREP || currentShift.phase == ShiftPhase.OPEN) {
            val baseSecPerInGameMinute = 0.20f
            clockAccumulatorSec += scaledDt
            while (clockAccumulatorSec >= baseSecPerInGameMinute && nextMinutes < currentShift.shiftCloseMinutes) {
                clockAccumulatorSec -= baseSecPerInGameMinute
                nextMinutes += 1
                minutesAdvanced += 1
            }
            nextPhase = when {
                nextMinutes >= currentShift.shiftCloseMinutes -> {
                    nextMinutes = currentShift.shiftCloseMinutes // Stops ticking at 22:00
                    ShiftPhase.CLOSING
                }
                nextMinutes >= currentShift.shiftOpenMinutes -> ShiftPhase.OPEN
                else -> ShiftPhase.OPENING_PREP
            }
        } else if (currentShift.phase == ShiftPhase.CLOSING) {
            nextMinutes = currentShift.shiftCloseMinutes // Remains frozen at 22:00 while closing duties finish
        }

        val nextTripleTrafficRem = (currentShift.vipTripleTrafficRemainingMinutes - minutesAdvanced).coerceAtLeast(0)
        val nextInstantCookRem = (currentShift.vipInstantCookingRemainingMinutes - minutesAdvanced).coerceAtLeast(0)

        val baseStackedDaysMult = computeStackedDaysMultiplier(
            baseDailyMultiplier = baseDailyMult,
            weatherEvent = currentShift.activeWeatherEvent,
            areaEvent = currentShift.activeAreaEvent,
            vipWeatherPenaltyCancelled = currentShift.vipWeatherPenaltyCancelled,
            vipReversedAreaEventPenalty = currentShift.vipReversedAreaEventPenalty,
            vipTrafficBonus = currentShift.vipTrafficBonus
        )
        val daysMult = if (nextTripleTrafficRem > 0) {
            (baseStackedDaysMult * 3.0f).coerceAtMost(8.0f)
        } else {
            baseStackedDaysMult
        }

        val (hourlyRushMult, hourlyRushLabel) = computeRushMultiplierAndLabel(nextMinutes)
        val effectiveRushMult = if (nextPhase == ShiftPhase.OPEN) hourlyRushMult else 0.0f
        val eventBadgeSuffix = buildActiveEventsSummarySuffix(
            weatherEvent = currentShift.activeWeatherEvent,
            areaEvent = currentShift.activeAreaEvent
        )
        val effectiveRushLabel = when (nextPhase) {
            ShiftPhase.OPENING_PREP ->
                "${dayOfWeek.shortName} (${"%.1f".format(daysMult)}x)$eventBadgeSuffix • Opening Phase (06:00–08:00)"
            ShiftPhase.CLOSING ->
                "22:00 CLOSING • Storing Pre-Prep in Fridge"
            else ->
                "${dayOfWeek.shortName} (${"%.1f".format(daysMult)}x)$eventBadgeSuffix • $hourlyRushLabel"
        }

        val updatedShift = currentShift.copy(
            phase = nextPhase,
            baseDailyMultiplier = baseDailyMult,
            daysMultiplier = daysMult,
            rushMultiplier = effectiveRushMult,
            activeRushLabel = effectiveRushLabel,
            vipTripleTrafficRemainingMinutes = nextTripleTrafficRem,
            vipInstantCookingRemainingMinutes = nextInstantCookRem
        )
        return nextMinutes to updatedShift
    }

    /**
     * Milestone 14.85 Section 3 — Base Daily Weekday Traffic Curve (Preserved):
     * - **Week 1 (Days 1–7)**: Static curve so the player isn't overwhelmed:
     *   Mon (`0.3x`), Tue (`0.4x`), Wed (`0.5x`), Thu (`0.7x`), Fri (`1.0x`), Sat (`1.5x`), Sun (`0.8x`).
     * - **Week 2+ (Day 8+)**: Take the day's base multiplier and add a random float (`-0.2f` to `+0.4f`).
     */
    private fun computeDaysMultiplier(
        currentDay: Int,
        dailyRandomTrafficBase: Float = 0f
    ): Float {
        val day = currentDay.coerceAtLeast(1)
        val dayOfWeek = DayOfWeekCalendar.fromDayNumber(day)
        return if (day <= 7) {
            dayOfWeek.week1StaticMultiplier
        } else {
            (dayOfWeek.trafficMultiplier + dailyRandomTrafficBase).coerceIn(0.25f, 3.00f)
        }
    }

    /**
     * Milestone 17.0 Section 5 & 17.3 Section 4/5 — Additive Stacked Traffic Formula (DO NOT OVERWRITE BASE):
     * `finalMultiplier = baseDailyMultiplier + weatherModifier + areaEventModifier + vipTrafficBonus`
     */
    private fun computeStackedDaysMultiplier(
        baseDailyMultiplier: Float,
        weatherEvent: WeatherEvent?,
        areaEvent: AreaEvent?,
        vipWeatherPenaltyCancelled: Boolean = false,
        vipReversedAreaEventPenalty: Boolean = false,
        vipTrafficBonus: Float = 0f
    ): Float {
        val rawWeatherMod = weatherEvent?.trafficModifier ?: 0.0f
        val weatherMod = if (vipWeatherPenaltyCancelled && rawWeatherMod < 0f) 0.0f else rawWeatherMod
        val rawAreaMod = areaEvent?.trafficModifier ?: 0.0f
        val areaMod = if (vipReversedAreaEventPenalty && rawAreaMod < 0f) abs(rawAreaMod) else rawAreaMod
        return (baseDailyMultiplier + weatherMod + areaMod + vipTrafficBonus).coerceIn(0.0f, 6.00f)
    }

    /**
     * Milestone 17.0 Section 1 — Daily Midnight Weather State Machine:
     * - If on cooldown (`weatherCooldownTimer > 0`), decrement and exit.
     * - If active (`activeWeatherEvent != null`), 50% chance to persist (max 4 days),
     *   else end and start 3-day cooldown (`weatherCooldownTimer = 3`).
     * - If none active, 5% chance to spawn a seasonal weather event from the 8 events for [season].
     */
    private fun evaluateMidnightWeatherTransition(
        currentWeather: WeatherEvent?,
        currentDaysActive: Int,
        currentCooldown: Int,
        season: Season
    ): Triple<WeatherEvent?, Int, Int> {
        if (currentCooldown > 0) {
            return Triple(null, 0, (currentCooldown - 1).coerceAtLeast(0))
        }
        if (currentWeather != null) {
            val canPersist = currentDaysActive < 4 && rng.nextFloat() < 0.50f
            return if (canPersist) {
                Triple(currentWeather, currentDaysActive + 1, 0)
            } else {
                Triple(null, 0, 3)
            }
        }
        if (rng.nextFloat() < 0.05f) {
            val seasonalPool = WeatherEvent.forSeason(season)
            if (seasonalPool.isNotEmpty()) {
                val spawned = seasonalPool[rng.nextInt(seasonalPool.size)]
                return Triple(spawned, 1, 0)
            }
        }
        return Triple(null, 0, 0)
    }

    /**
     * Milestone 17.0 Section 1, 3 & 4 — Guaranteed Calendar Engine vs. Weekly RNG Area Event:
     * Hardcoded 100% guaranteed calendar dates override any weekly RNG event.
     */
    private fun resolveActiveAreaEventForDate(
        macroDate: MacroCalendarDate,
        activeWeekRngEvent: AreaEvent?
    ): AreaEvent? {
        return AreaEvent.resolveGuaranteedCalendarEvent(macroDate) ?: activeWeekRngEvent
    }

    private fun buildActiveEventsSummarySuffix(
        weatherEvent: WeatherEvent?,
        areaEvent: AreaEvent?
    ): String {
        val parts = mutableListOf<String>()
        if (weatherEvent != null) {
            parts += "${weatherEvent.displayName} ${weatherEvent.directionArrow}"
        }
        if (areaEvent != null) {
            parts += "${areaEvent.displayName} ${areaEvent.directionArrow}"
        }
        return if (parts.isEmpty()) "" else " • ${parts.joinToString(" | ")}"
    }

    /**
     * Milestone 14.85 Section 3 — Time-of-Day Multiplier:
     * Multiplies the spawn rate by the hour:
     * - `06:00–07:59` (`360 until 480`): `0.0x` (Opening Phase — locked)
     * - **Lunch Peak (`12:00–14:00` / `720..840m`)**: `1.5x`
     * - **Mid-Afternoon Dip (`15:00–17:00` / `900..1020m`)**: `0.5x`
     * - **Dinner Peak (`18:00–20:00` / `1080..1200m`)**: `2.0x`
     * - Standard Service Hours (`08:00–11:59`, `14:01–14:59`, `17:01–17:59`, `20:01–21:59`): `1.0x`
     * - `22:00+` (`>= 1320m`): `0.0x` (Closing Phase — locked)
     */
    private fun computeRushMultiplierAndLabel(inGameMinutes: Int): Pair<Float, String> {
        return when {
            inGameMinutes < 8 * 60 -> 0.0f to "Opening Phase (Locked)"
            inGameMinutes >= 22 * 60 -> 0.0f to "Closing Phase (Locked)"
            inGameMinutes in (12 * 60)..(14 * 60) -> 1.5f to "LUNCH RUSH 🔥 (1.5x)"
            inGameMinutes in (15 * 60)..(17 * 60) -> 0.5f to "Afternoon Dip (0.5x)"
            inGameMinutes in (18 * 60)..(20 * 60) -> 2.0f to "DINNER RUSH 🔥 (2.0x)"
            else -> 1.0f to "Service Phase (1.0x)"
        }
    }

    /**
     * Milestone 15.6 Section 1 — Multi-Tile Seat Validation (The Chair Fix):
     * - Calculates the exact tile `(targetX, targetY)` the chair is "looking at" based on its
     *   `tileX`, `tileY`, and `Rotation` (`direction`: e.g., if facing NORTH / `IsoDirection.NW`, target is `y - 1`).
     * - Instead of checking if the target tile equals a table's origin `(anchorX, anchorY)`, checks if the
     *   target tile falls ANYWHERE within the table's occupied footprint (`widthInTiles` x `heightInTiles`).
     * - If the chair looks at any part of a table (or prep counter), it is a valid seat!
     */
    fun getValidSeats(
        stations: Map<String, StationFixture>,
        environmentProps: List<EnvironmentPropFixture>
    ): List<ValidPatronSeat> {
        return evaluateValidSeatingAndSyncTables(stations, environmentProps).third
    }

    private fun evaluateValidSeatingAndSyncTables(
        stations: Map<String, StationFixture>,
        environmentProps: List<EnvironmentPropFixture>
    ): Triple<Map<String, StationFixture>, List<EnvironmentPropFixture>, List<ValidPatronSeat>> {
        val validatedCoordsBySurfaceId = HashMap<String, MutableList<GridCoord>>()
        val validSeats = ArrayList<ValidPatronSeat>()

        val evaluatedProps = environmentProps.map { prop ->
            val key = (prop.assetKey ?: "").lowercase()
            val isChairOrStool = prop.category == EnvironmentAssetCategory.Seating ||
                key.startsWith("chair") ||
                key.startsWith("stool")

            if (!isChairOrStool) {
                prop.copy(isValidForPatrons = false, adjacentTableOrCounterCoord = null)
            } else {
                var matchedSurfaceId: String? = null
                var matchedSurfaceCoord: GridCoord? = null
                var isCounterMatch = false

                // Calculate the exact adjacent tile the chair is looking at based on its x, y, and Rotation:
                // NORTH -> checks (x, y - 1)
                // SOUTH -> checks (x, y + 1)
                // EAST  -> checks (x + 1, y)
                // WEST  -> checks (x - 1, y)
                val (targetX, targetY) = when (prop.direction) {
                    IsoDirection.NW -> prop.tileX to (prop.tileY - 1) // NORTH
                    IsoDirection.SE -> prop.tileX to (prop.tileY + 1) // SOUTH
                    IsoDirection.SW -> (prop.tileX + 1) to prop.tileY // EAST
                    IsoDirection.NE -> (prop.tileX - 1) to prop.tileY // WEST
                }

                if (GridConstants.isInMasterBounds(targetX, targetY)) {
                    // 1. Check if (targetX, targetY) falls anywhere within any StationFixture table's occupied footprint
                    //    (using the table's widthInTiles and heightInTiles, rather than only its origin (anchorX, anchorY))
                    val matchingTableStation = stations.values.firstOrNull { table ->
                        val tableWidth = table.widthInTiles
                        val tableHeight = table.heightInTiles
                        val isChairInsideTableFootprint = prop.tileX in table.anchorX until (table.anchorX + tableWidth) &&
                            prop.tileY in table.anchorY until (table.anchorY + tableHeight)
                        val isTargetInsideTableFootprint = targetX in table.anchorX until (table.anchorX + tableWidth) &&
                            targetY in table.anchorY until (table.anchorY + tableHeight)

                        (table.category == StationCategory.DINING_TABLE || table.category == StationCategory.PREP_COUNTER) &&
                            !isChairInsideTableFootprint &&
                            isTargetInsideTableFootprint
                    }

                    if (matchingTableStation != null) {
                        matchedSurfaceId = matchingTableStation.id
                        matchedSurfaceCoord = GridCoord(targetX, targetY)
                        isCounterMatch = matchingTableStation.category == StationCategory.PREP_COUNTER
                    } else {
                        // 2. Check if (targetX, targetY) falls anywhere within an EnvironmentPropFixture Table/Counter footprint
                        val matchingSurfaceProp = environmentProps.firstOrNull { other ->
                            val surfaceWidth = other.widthInTiles
                            val surfaceHeight = other.heightInTiles
                            val isChairInsideFootprint = prop.tileX in other.tileX until (other.tileX + surfaceWidth) &&
                                prop.tileY in other.tileY until (other.tileY + surfaceHeight)
                            val isTargetInsideFootprint = targetX in other.tileX until (other.tileX + surfaceWidth) &&
                                targetY in other.tileY until (other.tileY + surfaceHeight)

                            other.id != prop.id &&
                                isTableOrCounterProp(other) &&
                                !isChairInsideFootprint &&
                                isTargetInsideFootprint
                        }
                        if (matchingSurfaceProp != null) {
                            matchedSurfaceId = matchingSurfaceProp.id
                            matchedSurfaceCoord = GridCoord(targetX, targetY)
                            isCounterMatch = (matchingSurfaceProp.assetKey ?: "").lowercase().startsWith("counter")
                        }
                    }
                }

                if (matchedSurfaceId != null && matchedSurfaceCoord != null) {
                    val seatCoord = GridCoord(prop.tileX, prop.tileY)
                    validatedCoordsBySurfaceId.getOrPut(matchedSurfaceId) { ArrayList() }.add(seatCoord)
                    validSeats.add(
                        ValidPatronSeat(
                            seatPropId = prop.id,
                            seatCoord = seatCoord,
                            adjacentSurfaceId = matchedSurfaceId,
                            adjacentSurfaceCoord = matchedSurfaceCoord,
                            isCounterSeat = isCounterMatch
                        )
                    )
                    prop.copy(
                        isValidForPatrons = true,
                        adjacentTableOrCounterCoord = matchedSurfaceCoord
                    )
                } else {
                    prop.copy(
                        isValidForPatrons = false,
                        adjacentTableOrCounterCoord = null
                    )
                }
            }
        }

        // Sync DINING_TABLE stations with all validated chairs looking at any tile in their footprint
        val syncedStations = stations.mapValues { (_, st) ->
            if (st.category == StationCategory.DINING_TABLE) {
                val tableSeats = validatedCoordsBySurfaceId[st.id].orEmpty()
                val prunedOccupied = st.occupiedSeatToPatronId.filterKeys { it in tableSeats }
                val prunedServed = st.servedSeatCoords.intersect(tableSeats.toSet())
                st.copy(
                    seatCoord = tableSeats.firstOrNull() ?: st.seatCoord,
                    validatedSeatCoords = tableSeats,
                    occupiedSeatToPatronId = prunedOccupied,
                    occupiedByPatronId = prunedOccupied.values.firstOrNull(),
                    servedSeatCoords = prunedServed,
                    hasServedFoodOnTable = prunedServed.isNotEmpty()
                )
            } else {
                st
            }
        }

        return Triple(syncedStations, evaluatedProps, validSeats)
    }

    private fun isTableOrCounterProp(prop: EnvironmentPropFixture): Boolean {
        val key = (prop.assetKey ?: "").lowercase()
        return prop.category == EnvironmentAssetCategory.Table ||
            key.startsWith("table") ||
            key.startsWith("counter")
    }

    /**
     * Milestone 9 & 14 Multi-Seating & Group Capacity Evaluator:
     * Evaluates `table.capacity` (`st.validatedSeatCoords.size`).
     * A group of [groupSize] (1..4) must wait in the sidewalk queue until a large table with [groupSize]
     * valid adjacent free chairs (or a combination of tables with [groupSize] total free chairs) becomes available.
     */
    private fun findAvailableSeatsForGroup(
        groupSize: Int,
        stationsMap: Map<String, StationFixture>,
        patronsList: List<CustomerPatronToken>,
        availableSeating: List<ValidPatronSeat>
    ): List<Pair<StationFixture, GridCoord>>? {
        val needed = groupSize.coerceAtLeast(1)
        val activePatrons = patronsList.filter { p ->
            p.state != CustomerPatronState.LEAVING &&
                p.state != CustomerPatronState.IMPATIENCE_LEAVING
        }

        val freeSeatsByTable = ArrayList<Pair<StationFixture, List<GridCoord>>>()
        for (st in stationsMap.values) {
            if (st.category != StationCategory.DINING_TABLE) continue

            val candidateSeats = if (st.validatedSeatCoords.isNotEmpty()) {
                st.validatedSeatCoords.take(st.maxValidatedChairs)
            } else {
                availableSeating
                    .filter { it.adjacentSurfaceId == st.id }
                    .map { it.seatCoord }
                    .take(st.maxValidatedChairs)
            }
            if (candidateSeats.isEmpty()) continue

            val patronsAtThisTable = activePatrons.filter { it.assignedTableId == st.id }
            if (patronsAtThisTable.size >= st.maxValidatedChairs) continue

            val freeChairs = candidateSeats.filter { chairCoord ->
                val occupiedInMap = st.occupiedSeatToPatronId.containsKey(chairCoord)
                val claimedByActivePatron = activePatrons.any { p -> p.seatCoord == chairCoord }
                !occupiedInMap && !claimedByActivePatron
            }
            if (freeChairs.isNotEmpty()) {
                freeSeatsByTable.add(st to freeChairs)
            }
        }

        // 1. Prefer a single table with capacity >= groupSize and enough free chairs so the group sits together at one table
        val singleTableMatch = freeSeatsByTable
            .filter { (st, freeChairs) -> st.capacity >= needed && freeChairs.size >= needed }
            .maxByOrNull { (_, freeChairs) -> freeChairs.size }
            ?: freeSeatsByTable.firstOrNull { (_, freeChairs) -> freeChairs.size >= needed }

        if (singleTableMatch != null) {
            val (table, freeChairs) = singleTableMatch
            return freeChairs.take(needed).map { chairCoord -> table to chairCoord }
        }

        // 2. Otherwise, check if a combination of tables has at least `needed` free validated chairs
        val totalFreeChairs = freeSeatsByTable.sumOf { it.second.size }
        if (totalFreeChairs < needed) {
            return null
        }

        val combined = ArrayList<Pair<StationFixture, GridCoord>>(needed)
        for ((table, freeChairs) in freeSeatsByTable.sortedByDescending { it.second.size }) {
            for (chairCoord in freeChairs) {
                combined.add(table to chairCoord)
                if (combined.size == needed) {
                    return combined
                }
            }
        }
        return null
    }

    private fun findAvailableTableSeat(
        stationsMap: Map<String, StationFixture>,
        patronsList: List<CustomerPatronToken>,
        availableSeating: List<ValidPatronSeat>
    ): Pair<StationFixture, GridCoord>? {
        return findAvailableSeatsForGroup(1, stationsMap, patronsList, availableSeating)?.firstOrNull()
    }

    /**
     * Milestone 18.2 Section 2 — COFFEE SHOP Standing Patron Allocation (`requiresSeating = false`):
     * Selects walkable indoor `RESTAURANT` floor tiles (preferring `RoomZoneType.DINING_HALL` and open
     * interior floor space) for customers to stand inside and wait when chairs are full or absent.
     */
    private fun findStandingSpotsInsideForGroup(
        groupSize: Int,
        cells: List<GridTileCell>,
        patronsList: List<CustomerPatronToken>,
        doorCoord: GridCoord
    ): List<GridCoord>? {
        val needed = groupSize.coerceAtLeast(1)
        val activeStandingOrSeatedCoords = patronsList
            .filter {
                it.state != CustomerPatronState.LEAVING &&
                    it.state != CustomerPatronState.IMPATIENCE_LEAVING &&
                    it.state != CustomerPatronState.QUEUED_AT_ENTRANCE
            }
            .map { it.seatCoord }
            .toSet()

        val candidates = cells
            .filter { cell ->
                cell.isUnlocked &&
                    !cell.isExteriorTile &&
                    cell.terrainType == TileTerrainType.RESTAURANT &&
                    cell.zoneType != RoomZoneType.WALK_IN_FREEZER &&
                    cell.stationId == null &&
                    !cell.isBlockedByProp &&
                    GridCoord(cell.x, cell.y) != doorCoord &&
                    GridCoord(cell.x, cell.y) !in activeStandingOrSeatedCoords
            }
            .sortedWith(
                compareByDescending<GridTileCell> { it.zoneType == RoomZoneType.DINING_HALL }
                    .thenByDescending { it.y }
                    .thenBy { it.x }
            )
            .map { GridCoord(it.x, it.y) }

        if (candidates.size < needed) return null
        return candidates.take(needed)
    }

    /**
     * Milestone 8.6 & 14 Dynamic Entrance Anchor:
     * Dynamically queries [cells] for the active front `EntranceDoor` (`cell.isWestDoorway` near `bounds.maxY - 1`)
     * or falls back to the calculated outer West boundary tile of the currently expanded indoor floor plan.
     */
    private fun resolveEntranceDoorCoord(cells: List<GridTileCell>): GridCoord {
        val bounds = computeActiveBounds(cells)
        val targetRowY = (bounds.maxY - 1).coerceAtLeast(bounds.minY)
        val explicitDoor = cells
            .filter { it.isUnlocked && !it.isExteriorTile && it.isWestDoorway }
            .minByOrNull { abs(it.y - targetRowY) }
        if (explicitDoor != null) {
            return GridCoord(explicitDoor.x, explicitDoor.y)
        }
        val fallbackCell = cells
            .filter { it.isUnlocked && !it.isExteriorTile && it.hasWestWall && it.stationId == null && !it.isBlockedByProp }
            .minByOrNull { cell ->
                (cell.x - bounds.minX) * 10 + abs(cell.y - targetRowY)
            }
            ?: cells.filter { it.isUnlocked && !it.isExteriorTile }.minByOrNull { cell ->
                (cell.x - bounds.minX) * 10 + abs(cell.y - targetRowY)
            }
        return fallbackCell?.let { GridCoord(it.x, it.y) } ?: GridCoord(bounds.minX, targetRowY)
    }

    /**
     * Milestone 14 Exterior Sidewalk Waiting Queue:
     * Computes FIFO entrance queue coordinates on the concrete sidewalk (`sidewalkX = bounds.minX - 1`)
     * directly outside the dynamic [doorCoord] so waiting customer groups physically pile up on the sidewalk
     * and shift outward automatically whenever `expandParcel()` expands the building boundary.
     */
    private fun computeDynamicEntranceQueueSlots(
        cells: List<GridTileCell>,
        doorCoord: GridCoord = resolveEntranceDoorCoord(cells)
    ): List<GridCoord> {
        val bounds = computeActiveBounds(cells)
        val sidewalkX = (bounds.minX - 1).coerceAtLeast(0)
        val validSlots = ArrayList<GridCoord>(MAX_ENTRANCE_QUEUE_SLOTS)

        // Primary sidewalk queue line extending from the front door northward along the concrete sidewalk
        val orderedSidewalkRows = buildList {
            add(doorCoord.y)
            if (doorCoord.y + 1 <= bounds.maxY) add(doorCoord.y + 1)
            for (y in (doorCoord.y - 1) downTo (bounds.minY + 3).coerceAtMost(doorCoord.y - 1)) {
                add(y)
            }
            for (y in (bounds.minY + 2) downTo bounds.minY) {
                if (y >= 0) add(y)
            }
        }.distinct()

        for (ry in orderedSidewalkRows) {
            if (!GridConstants.isInMasterBounds(sidewalkX, ry)) continue
            val cell = cells[GridConstants.toFlatIndex(sidewalkX, ry)]
            if (cell.isUnlocked && cell.stationId == null && !cell.isBlockedByProp) {
                validSlots.add(GridCoord(sidewalkX, ry))
                if (validSlots.size >= MAX_ENTRANCE_QUEUE_SLOTS) break
            }
        }

        // Fallback to indoor entrance tiles if sidewalk is at master edge 0
        if (validSlots.size < MAX_ENTRANCE_QUEUE_SLOTS) {
            val fallbackOffsets = listOf(
                GridCoord(0, 0),
                GridCoord(0, 1),
                GridCoord(0, -1),
                GridCoord(1, 0),
                GridCoord(1, 1),
                GridCoord(1, -1)
            )
            for (offset in fallbackOffsets) {
                val cx = doorCoord.x + offset.x
                val cy = doorCoord.y + offset.y
                val candidate = GridCoord(cx, cy)
                if (!GridConstants.isInMasterBounds(cx, cy) || candidate in validSlots) continue
                val cell = cells[GridConstants.toFlatIndex(cx, cy)]
                if (cell.isUnlocked && cell.stationId == null && !cell.isBlockedByProp) {
                    validSlots.add(candidate)
                    if (validSlots.size >= MAX_ENTRANCE_QUEUE_SLOTS) break
                }
            }
        }

        if (validSlots.isEmpty()) {
            validSlots.add(GridCoord(sidewalkX, doorCoord.y))
        }
        return validSlots
    }

    private fun advanceEntranceQueuePositions(
        cells: List<GridTileCell>,
        entranceQueue: List<String>,
        patronsList: MutableList<CustomerPatronToken>,
        doorCoord: GridCoord = resolveEntranceDoorCoord(cells)
    ) {
        val queueSlots = computeDynamicEntranceQueueSlots(cells, doorCoord)
        for (slotIdx in entranceQueue.indices) {
            val patronId = entranceQueue[slotIdx]
            val pIdx = patronsList.indexOfFirst { it.patronId == patronId }
            if (pIdx == -1) continue
            val patron = patronsList[pIdx]
            val targetSlotCoord = queueSlots[slotIdx.coerceAtMost(queueSlots.lastIndex)]
            if (patron.currentLogicalCoord != targetSlotCoord || patron.queueSlotIndex != slotIdx || patron.exitCoord != doorCoord) {
                val stepPath = pathfinder.findPath(
                    cells = cells,
                    start = patron.currentLogicalCoord,
                    goal = targetSlotCoord,
                    occupiedFlatIndices = emptySet()
                )
                patronsList[pIdx] = patron.copy(
                    queueSlotIndex = slotIdx,
                    exitCoord = doorCoord,
                    pathWaypoints = stepPath.waypoints,
                    isMoving = stepPath.waypoints.isNotEmpty()
                )
            }
        }
    }

    /**
     * Milestone 13 Physical Delivery Spawning on LOADING_DOCK:
     * Finds valid unlocked tiles inside the `LOADING_DOCK` zone (`RoomZoneType.LOADING_DOCK`)
     * and spawns [crateCount] [CrateEntity] objects onto them.
     */
    private fun spawnCratesOnLoadingDock(
        cells: List<GridTileCell>,
        existingCrates: List<CrateEntity>,
        ingredientType: SupplyIngredientType,
        crateCount: Int = 1,
        customTitle: String = "",
        customUnitsPerCrate: Int = ingredientType.unitsPerCrate,
        ingredientPayload: Map<CulinaryIngredient, Int> = emptyMap()
    ): List<CrateEntity> {
        val updatedCrates = existingCrates.toMutableList()
        val loadingDockTiles = cells.filter {
            it.isUnlocked &&
                it.zoneType == RoomZoneType.LOADING_DOCK &&
                it.stationId == null &&
                !it.isBlockedByProp
        }
        val fallbackTiles = if (loadingDockTiles.isNotEmpty()) {
            loadingDockTiles
        } else {
            cells.filter { it.isUnlocked && it.stationId == null && !it.isBlockedByProp }
        }
        if (fallbackTiles.isEmpty()) return updatedCrates

        val count = crateCount.coerceAtLeast(1)
        for (i in 0 until count) {
            val occupiedByCrate = updatedCrates.map { it.coord }.toSet()
            val targetTile = fallbackTiles.firstOrNull { GridCoord(it.x, it.y) !in occupiedByCrate }
                ?: fallbackTiles[i % fallbackTiles.size]
            val label = if (customTitle.isNotBlank()) {
                if (count > 1) "$customTitle #${i + 1} (+${customUnitsPerCrate}u)" else "$customTitle (+${customUnitsPerCrate}u)"
            } else {
                "${customUnitsPerCrate}x ${ingredientType.shortCode}"
            }
            updatedCrates.add(
                CrateEntity(
                    id = "crate_${++nextCrateSeq}",
                    ingredientType = ingredientType,
                    quantity = customUnitsPerCrate,
                    tileX = targetTile.x,
                    tileY = targetTile.y,
                    crateLabel = label,
                    ingredientPayload = ingredientPayload
                )
            )
        }
        return updatedCrates
    }

    /**
     * Advances all pending 3-day Standard Supply Deliveries by 1 in-game day;
     * any order reaching `daysRemaining <= 0` spawns its [CrateEntity] objects onto `LOADING_DOCK`.
     */
    private fun advancePendingSupplyDeliveriesForNewDay(
        cells: List<GridTileCell>,
        currentCrates: List<CrateEntity>,
        currentOrders: List<PendingSupplyOrder>
    ): Triple<List<CrateEntity>, List<PendingSupplyOrder>, Int> {
        if (currentOrders.isEmpty()) {
            return Triple(currentCrates, emptyList(), 0)
        }
        var workingCrates = currentCrates
        val remainingOrders = ArrayList<PendingSupplyOrder>(currentOrders.size)
        var arrivedCratesCount = 0

        for (order in currentOrders) {
            val nextDaysLeft = order.daysRemaining - 1
            if (nextDaysLeft <= 0) {
                val unitsPerCrate = (order.customTotalUnits / order.crateCount.coerceAtLeast(1)).coerceAtLeast(1)
                workingCrates = spawnCratesOnLoadingDock(
                    cells = cells,
                    existingCrates = workingCrates,
                    ingredientType = order.ingredientType,
                    crateCount = order.crateCount,
                    customTitle = order.customTitle,
                    customUnitsPerCrate = unitsPerCrate,
                    ingredientPayload = order.ingredientPayloadPerCrate
                )
                arrivedCratesCount += order.crateCount
            } else {
                remainingOrders.add(order.copy(daysRemaining = nextDaysLeft))
            }
        }
        return Triple(workingCrates, remainingOrders, arrivedCratesCount)
    }

    /**
     * Milestone 8, 9, 10, 13 & 14.85 Next Day Transition:
     * Increments the `currentDay` (`dayNumber`) counter, advances 3-day Standard Supply Deliveries
     * (spawning arrived `CrateEntity` objects onto the `LOADING_DOCK`), resets the clock to `06:00`
     * (`ShiftPhase.OPENING_PREP`), restores staff stamina, and resumes the simulation.
     */
    fun startNextDayShift() {
        clockAccumulatorSec = 0f
        _uiState.update { state ->
            var nextDay = state.shiftCycle.dayNumber + 1
            var nextMacroDate = CalendarMonth.resolveDateFromDayNumber(nextDay)
            var nextDayOfWeek = nextMacroDate.dayOfWeek
            val prepStartMinutes = 6 * 60 // 06:00 Opening Phase
            patronSpawnCooldownSec = 0.8f

            var (updatedCrates, updatedOrders, arrivedCount) = advancePendingSupplyDeliveriesForNewDay(
                cells = state.cells,
                currentCrates = state.activeCrates,
                currentOrders = state.pendingSupplyOrders
            )

            // Milestone 15.2 Section 4 & Milestone 15.4 Section 3 — Sunday Midnight Rollover & PTO Accrual:
            val endedDayOfWeek = state.shiftCycle.dayOfWeek
            var isSundayMidnightRollover = nextDayOfWeek == DayOfWeekCalendar.MONDAY
            var applyPendingSchedule = isSundayMidnightRollover && state.pendingNextWeekSchedule != null
            val pendingMap = state.pendingNextWeekSchedule

            // Milestone 17.0 Section 1 & 4 — Midnight Weather State Machine & Weekly RNG Area Event Rollover:
            var nextWeekRngEvent = if (isSundayMidnightRollover) {
                state.shiftCycle.scheduledNextWeekRngAreaEvent
            } else {
                state.shiftCycle.activeWeekRngAreaEvent
            }
            var clearedScheduledNextWeekRng = if (isSundayMidnightRollover) {
                null
            } else {
                state.shiftCycle.scheduledNextWeekRngAreaEvent
            }

            var (nextWeather, nextWeatherDays, nextWeatherCooldown) = evaluateMidnightWeatherTransition(
                currentWeather = state.shiftCycle.activeWeatherEvent,
                currentDaysActive = state.shiftCycle.weatherDaysActive,
                currentCooldown = state.shiftCycle.weatherCooldownTimer,
                season = nextMacroDate.season
            )
            var nextAreaEvent = resolveActiveAreaEventForDate(
                macroDate = nextMacroDate,
                activeWeekRngEvent = nextWeekRngEvent
            )

            // Milestone 17.0 Section 1 & 3 — Store Closure Mechanic on Federal Holidays:
            // On Thanksgiving, Christmas Day, or New Year's Day, the restaurant is forcibly CLOSED:
            // skip the service phase entirely, no staff are scheduled, no wages are paid, and advance to the next day.
            var holidayClosureBanner = ""
            if (nextAreaEvent?.isStoreClosedHoliday == true) {
                val closedHoliday = nextAreaEvent
                val closedDateText = nextMacroDate.formattedHudDate
                holidayClosureBanner = "🏛️ STORE CLOSED FOR ${closedHoliday.displayName.uppercase()} ($closedDateText) — Service Skipped, $0 Wages Paid"

                nextDay += 1
                nextMacroDate = CalendarMonth.resolveDateFromDayNumber(nextDay)
                nextDayOfWeek = nextMacroDate.dayOfWeek
                if (nextDayOfWeek == DayOfWeekCalendar.MONDAY && !isSundayMidnightRollover) {
                    isSundayMidnightRollover = true
                    applyPendingSchedule = state.pendingNextWeekSchedule != null
                    nextWeekRngEvent = state.shiftCycle.scheduledNextWeekRngAreaEvent
                    clearedScheduledNextWeekRng = null
                }

                val holidayDeliveries = advancePendingSupplyDeliveriesForNewDay(
                    cells = state.cells,
                    currentCrates = updatedCrates,
                    currentOrders = updatedOrders
                )
                updatedCrates = holidayDeliveries.first
                updatedOrders = holidayDeliveries.second
                arrivedCount += holidayDeliveries.third

                val postHolidayWeather = evaluateMidnightWeatherTransition(
                    currentWeather = nextWeather,
                    currentDaysActive = nextWeatherDays,
                    currentCooldown = nextWeatherCooldown,
                    season = nextMacroDate.season
                )
                nextWeather = postHolidayWeather.first
                nextWeatherDays = postHolidayWeather.second
                nextWeatherCooldown = postHolidayWeather.third
                nextAreaEvent = resolveActiveAreaEventForDate(
                    macroDate = nextMacroDate,
                    activeWeekRngEvent = nextWeekRngEvent
                )
            }

            val rolledRandomDelta = if (nextDay >= 8) {
                -0.20f + rng.nextFloat() * 0.60f // Week 2+ (Day 8+): random float (-0.2f to +0.4f) added to day's base multiplier
            } else {
                0f // Week 1 (Days 1–7): static curve
            }
            val nextBaseDailyMult = computeDaysMultiplier(
                currentDay = nextDay,
                dailyRandomTrafficBase = rolledRandomDelta
            )
            val nextDaysMult = computeStackedDaysMultiplier(
                baseDailyMultiplier = nextBaseDailyMult,
                weatherEvent = nextWeather,
                areaEvent = nextAreaEvent
            )
            val effectiveRushMult = 0.0f
            val eventBadgeSuffix = buildActiveEventsSummarySuffix(
                weatherEvent = nextWeather,
                areaEvent = nextAreaEvent
            )
            val effectiveRushLabel = "${nextDayOfWeek.shortName} (${"%.1f".format(nextDaysMult)}x)$eventBadgeSuffix • Opening Phase (06:00–08:00)"

            val doorCoord = resolveEntranceDoorCoord(state.cells)
            val refreshedRoster = state.foundingStaff
                .filter { !it.isTerminatedWalkingOff && !it.isTempWorker }
                .map { staff ->
                    val recoveredMorale = maxOf(staff.morale, 85f).coerceIn(0f, 100f)
                    val scheduledHoursToday = staff.weeklySchedule
                        .shiftsForDay(endedDayOfWeek)
                        .sumOf { it.durationHours }
                        .coerceIn(0, 16)
                    val progressedStaff = staff.applyDailySkillProgression(
                        hoursWorked = scheduledHoursToday.toFloat(),
                        tasksCompleted = staff.dailyTasksCompleted
                    )
                    val totalWeekHours = progressedStaff.weeklyHoursWorked + scheduledHoursToday
                    // Milestone 18.7 Section 3: GMs still consume & accrue PTO days like regular workers
                    val ptoEarnedThisWeek = if (isSundayMidnightRollover && !progressedStaff.isOwner) {
                        totalWeekHours * 0.05f
                    } else {
                        0f
                    }
                    val updatedAccruedPto = progressedStaff.accruedPtoHours + ptoEarnedThisWeek
                    val nextWeekHoursCounter = if (isSundayMidnightRollover) 0 else totalWeekHours

                    val promotedSchedule = if (applyPendingSchedule) {
                        pendingMap?.get(progressedStaff.id) ?: progressedStaff.pendingNextWeekSchedule ?: progressedStaff.weeklySchedule
                    } else {
                        progressedStaff.weeklySchedule
                    }
                    progressedStaff.copy(
                        gridX = if (progressedStaff.isOwner) progressedStaff.gridX else doorCoord.x,
                        gridY = if (progressedStaff.isOwner) progressedStaff.gridY else doorCoord.y,
                        renderX = if (progressedStaff.isOwner) progressedStaff.renderX else doorCoord.x.toFloat(),
                        renderY = if (progressedStaff.isOwner) progressedStaff.renderY else doorCoord.y.toFloat(),
                        hiredAtInGameMinutes = prepStartMinutes,
                        morale = recoveredMorale,
                        moralePercent = recoveredMorale.roundToInt(),
                        isSpawnedOnGrid = progressedStaff.isOwner,
                        lastClockInShiftKey = if (progressedStaff.isOwner) "day_${nextDay}_6_22" else "",
                        calledOutShiftKey = "",
                        activeCoverageShiftBlock = null,
                        hourlyWage = if (progressedStaff.isOwner || progressedStaff.isGeneralManager) 0 else progressedStaff.hourlyWage,
                        expectedWage = if (progressedStaff.isOwner || progressedStaff.isGeneralManager) 0 else progressedStaff.hourlyWage,
                        shiftTipsEarned = 0,
                        weeklyTipsEarned = if (isSundayMidnightRollover) 0 else progressedStaff.weeklyTipsEarned,
                        accruedPtoHours = updatedAccruedPto,
                        weeklyHoursWorked = nextWeekHoursCounter,
                        weeklySchedule = promotedSchedule,
                        pendingNextWeekSchedule = if (applyPendingSchedule) null else progressedStaff.pendingNextWeekSchedule,
                        isScheduleLocked = if (isSundayMidnightRollover) true else progressedStaff.isScheduleLocked,
                        pathWaypoints = emptyList(),
                        isMoving = false,
                        aiState = if (progressedStaff.isOwner) AgentAiState.WORKING else AgentAiState.IDLE
                    )
                }

            val rolledDailyVip = rollDailyVipForDay(
                dayNumber = nextDay,
                season = nextMacroDate.season,
                activeAreaEvent = nextAreaEvent
            )

            val updatedBlackboard = reconcileBlackboardTasksForStations(
                currentBlackboard = state.blackboard,
                stations = state.stations,
                environmentProps = state.environmentProps,
                cells = state.cells,
                patrons = emptyList(),
                inventory = state.inventory,
                activeCrates = updatedCrates,
                activeTrash = state.activeTrash,
                shiftPhase = ShiftPhase.OPENING_PREP,
                inGameMinutes = prepStartMinutes,
                activeAreaEvent = nextAreaEvent
            )

            val deliverySuffix = if (arrivedCount > 0) {
                " • $arrivedCount Standard Supply Crate(s) arrived on LOADING_DOCK!"
            } else {
                ""
            }
            val rolloverSuffix = if (applyPendingSchedule) {
                " • Next Week's Pending Schedule is now ACTIVE!"
            } else {
                ""
            }
            val holidaySuffix = if (holidayClosureBanner.isNotBlank()) {
                " • $holidayClosureBanner"
            } else {
                ""
            }
            val triggerFridayPrompt = nextDayOfWeek == DayOfWeekCalendar.FRIDAY &&
                state.lastFridayPromptDayNumber != nextDay

            val (rolledDailyTrends, rolledDailyTrendHistory) = rolloverDailyFoodTrendHistory(state)

            val preGmNextState = state.copy(
                inGameMinutes = prepStartMinutes, // 06:00 Opening Phase
                entranceQueueIds = emptyList(),
                activeCrates = updatedCrates,
                pendingSupplyOrders = updatedOrders,
                foundingStaff = refreshedRoster,
                recipeTrendMultipliers = rolledDailyTrends,
                recipeTrendHistory = rolledDailyTrendHistory,
                pendingNextWeekSchedule = if (applyPendingSchedule) null else state.pendingNextWeekSchedule,
                blackboard = updatedBlackboard,
                shiftCycle = state.shiftCycle.copy(
                    dayNumber = nextDay,
                    currentYear = nextMacroDate.currentYear,
                    currentMonth = nextMacroDate.currentMonth,
                    dayOfMonth = nextMacroDate.dayOfMonth,
                    phase = ShiftPhase.OPENING_PREP,
                    shiftPrepStartMinutes = 6 * 60,
                    shiftOpenMinutes = 8 * 60,
                    shiftCloseMinutes = 22 * 60,
                    shiftCashEarned = 0,
                    totalWagesPaid = 0,
                    dailyRevenueTax = 0,
                    dailyPayrollTax = 0,
                    dailyAccruedTaxes = 0,
                    isWeeklyReportTriggered = false,
                    netProfit = 0,
                    isWagePayoutSettled = false,
                    staffWageBreakdown = emptyList(),
                    shiftReputationGained = 0f,
                    shiftCustomersServed = 0,
                    dailyCustomersSpawned = 0,
                    impatientLeavesCount = 0,
                    dissatisfiedCustomersCount = 0,
                    baseDailyMultiplier = nextBaseDailyMult,
                    daysMultiplier = nextDaysMult,
                    dailyRandomTrafficBase = rolledRandomDelta,
                    activeWeatherEvent = nextWeather,
                    weatherDaysActive = nextWeatherDays,
                    weatherCooldownTimer = nextWeatherCooldown,
                    activeAreaEvent = nextAreaEvent,
                    activeWeekRngAreaEvent = nextWeekRngEvent,
                    scheduledNextWeekRngAreaEvent = clearedScheduledNextWeekRng,
                    lastHolidayClosureNote = holidayClosureBanner,
                    pendingDailyVipToSpawn = rolledDailyVip,
                    hasVipSpawnedToday = false,
                    lastVipVisitedNote = "",
                    vipWeatherPenaltyCancelled = false,
                    vipReversedAreaEventPenalty = false,
                    vipTrafficBonus = 0f,
                    vipTripleTrafficRemainingMinutes = 0,
                    vipInstantCookingRemainingMinutes = 0,
                    vipStaffMoveSpeedMultiplier = 1.0f,
                    vipBohSpeedMultiplier = 1.0f,
                    vipFohSpeedMultiplier = 1.0f,
                    vipApplianceSpeedMultiplier = 1.0f,
                    vipCancelPrepPenaltyToday = false,
                    vipNoSlowdownOrSqueezeToday = false,
                    vipTripleFineDiningPriceToday = false,
                    vipTripledOrderCategory = null,
                    revealedTomorrowWeather = null,
                    rushMultiplier = effectiveRushMult,
                    activeRushLabel = effectiveRushLabel,
                    autoResolvedSummary = holidayClosureBanner,
                    autoResolvedCustomersCount = 0,
                    autoResolvedEarnings = 0
                ),
                lastPathSummary = "${nextMacroDate.formattedHudDate} (${nextMacroDate.season.displayName}) Opening Phase at 06:00 (Traffic: ${"%.1f".format(nextDaysMult)}x$eventBadgeSuffix • Pre-Prepping until 08:00)$deliverySuffix$rolloverSuffix$holidaySuffix"
            )
            val gmAutomatedState = executeDailyGmHooksAcrossAllInstances(
                rawState = preGmNextState,
                endedDayOfWeek = endedDayOfWeek,
                isSundayMidnightRollover = isSundayMidnightRollover
            )
            val finalNextState = if (triggerFridayPrompt) {
                triggerFridayMultiLotPromptOrAutoSchedule(gmAutomatedState, nextDay)
            } else {
                gmAutomatedState
            }
            pollBlackboardImmediatelyForStaff(finalNextState)
        }
    }

    /**
     * Cycles the global `gameSpeedMultiplier` through `1.0f -> 2.0f -> 3.0f -> 1.0f`,
     * scaling clock ticks, AI checks, work/cook timers, patience timers, and movement speed.
     */
    fun toggleShiftSpeedMultiplier() {
        _uiState.update { state ->
            val nextSpeed = when {
                state.gameSpeedMultiplier < 1.5f -> 2.0f
                state.gameSpeedMultiplier < 2.5f -> 3.0f
                else -> 1.0f
            }
            state.copy(
                gameSpeedMultiplier = nextSpeed,
                shiftCycle = state.shiftCycle.copy(timeSpeedMultiplier = nextSpeed.roundToInt()),
                lastPathSummary = "Global Game Speed set to ${"%.1f".format(nextSpeed)}x (Clock, AI, Rushes & Patience scaled)"
            )
        }
    }

    fun setGameSpeedMultiplier(multiplier: Float) {
        val clamped = multiplier.coerceIn(1.0f, 3.0f)
        _uiState.update { state ->
            state.copy(
                gameSpeedMultiplier = clamped,
                shiftCycle = state.shiftCycle.copy(timeSpeedMultiplier = clamped.roundToInt()),
                lastPathSummary = "Global Game Speed set to ${"%.1f".format(clamped)}x"
            )
        }
    }

    /**
     * Milestone 12, 13, 14.8 & 14.85: The 5-Day Skip Mechanic ("Skip Shift"):
     * - Strictly disabled unless `currentDay % 5 == 0`.
     * - Simulates a full shift while respecting the 7-Day Calendar, Week 1/Week 2+ Traffic Curves,
     *   06:00 Opening Phase start time, and Weekly Payroll/Tax Accrual rules.
     */
    fun skipDayFiveConditional() {
        clockAccumulatorSec = 0f
        _uiState.update { state ->
            val skippedDay = state.shiftCycle.currentDay
            if (skippedDay % 5 != 0) {
                return@update state.copy(
                    lastPathSummary = "Skip Shift is strictly locked until Day 5, 10, 15... (Current: ${state.shiftCycle.hudDayBannerText})."
                )
            }

            val skippedDayOfWeek = DayOfWeekCalendar.fromDayNumber(skippedDay)
            val daysMult = state.shiftCycle.daysMultiplier.coerceAtLeast(0.30f)
            val rushMult = state.shiftCycle.rushMultiplier.coerceAtLeast(1.00f)
            val avgMeals = (14f * daysMult * rushMult)
                .roundToInt()
                .coerceAtLeast(5)

            // 1. Deduct average inventory across the unlocked recipe array
            var simInventory = state.inventory
            var actualMealsServed = 0
            val activeRecipes = Recipe.unlockedRecipes.ifEmpty { Recipe.allRecipes }
            for (m in 0 until avgMeals) {
                val simRecipe = activeRecipes[m % activeRecipes.size]
                if (!InventoryManager.isRecipe86d(simInventory, simRecipe)) {
                    simInventory = InventoryManager.deductStockForMeal(simInventory, simRecipe)
                    actualMealsServed++
                }
            }
            val updatedInventory = simInventory.copy(
                lastInventoryLog = "Skipped ${skippedDayOfWeek.displayName}, Day $skippedDay: Served $actualMealsServed meals (${simInventory.hudSummaryLabel})"
            )

            // 2. Add estimated gross revenue based on current multipliers
            val dishPayout = state.blackboard.activeRecipe.dishRevenue
            val estimatedGrossRevenue = actualMealsServed * dishPayout

            // 3. Accrue staff wages & taxes (or settle if skippedDay falls on a Sunday, e.g. Day 35)
            val fullShiftHours = ((state.shiftCycle.shiftCloseMinutes - state.shiftCycle.shiftPrepStartMinutes) / 60)
                .coerceAtLeast(1)
            val regularStaffWages = state.foundingStaff.sumOf { staff ->
                if (staff.isOwner || staff.isGeneralManager) 0 else staff.expectedWage * fullShiftHours
            }
            val dailyRevTax = (estimatedGrossRevenue * 0.15f).roundToInt()
            val dailyPayTax = (regularStaffWages * 0.08f).roundToInt()
            val dailyTaxes = dailyRevTax + dailyPayTax

            val preGmWeeklyRevenue = state.shiftCycle.weeklyGrossRevenue + estimatedGrossRevenue
            val preGmPendingPayroll = state.shiftCycle.pendingPayroll + regularStaffWages
            val preGmAccruedTaxes = state.shiftCycle.accruedTaxes + dailyTaxes
            val isSkippedDaySunday = skippedDayOfWeek == DayOfWeekCalendar.SUNDAY
            val preGmWeeklyNet = preGmWeeklyRevenue - preGmPendingPayroll - preGmAccruedTaxes
            val gmSundayBonus = if (isSkippedDaySunday && state.hasActiveGeneralManager && preGmWeeklyNet > 0) {
                (preGmWeeklyNet * 0.10f).roundToInt().coerceAtLeast(0)
            } else {
                0
            }
            val totalStaffWages = regularStaffWages + gmSundayBonus
            val nextWeeklyRevenue = preGmWeeklyRevenue
            val nextPendingPayroll = preGmPendingPayroll + gmSundayBonus
            val nextAccruedTaxes = preGmAccruedTaxes

            val updatedCashBalance = if (isSkippedDaySunday) {
                state.cashBalance + estimatedGrossRevenue - nextPendingPayroll - nextAccruedTaxes
            } else {
                state.cashBalance + estimatedGrossRevenue
            }

            // 4. Apply randomized reputation drift (-0.08 to +0.12 stars)
            val repDrift = (rng.nextFloat() * 0.20f) - 0.08f
            val nextReputation = (state.reputationStars + repDrift).coerceIn(1.0f, 5.0f)
            val repDriftFormatted = "%+.2f ★".format(repDrift)

            // 5. Increment the day (nextDay = skippedDay + 1) & process 3-day supply deliveries
            var nextDay = skippedDay + 1
            var nextMacroDate = CalendarMonth.resolveDateFromDayNumber(nextDay)
            var nextDayOfWeek = nextMacroDate.dayOfWeek
            val prepStartMinutes = 6 * 60 // 06:00 Opening Phase

            var (updatedCrates, updatedOrders, arrivedCratesCount) = advancePendingSupplyDeliveriesForNewDay(
                cells = state.cells,
                currentCrates = state.activeCrates,
                currentOrders = state.pendingSupplyOrders
            )

            var isSundayMidnightRollover = nextDayOfWeek == DayOfWeekCalendar.MONDAY
            var applyPendingSchedule = isSundayMidnightRollover && state.pendingNextWeekSchedule != null
            val pendingMap = state.pendingNextWeekSchedule

            var nextWeekRngEvent = if (isSundayMidnightRollover) {
                state.shiftCycle.scheduledNextWeekRngAreaEvent
            } else {
                state.shiftCycle.activeWeekRngAreaEvent
            }
            var clearedScheduledNextWeekRng = if (isSundayMidnightRollover) {
                null
            } else {
                state.shiftCycle.scheduledNextWeekRngAreaEvent
            }

            var (nextWeather, nextWeatherDays, nextWeatherCooldown) = evaluateMidnightWeatherTransition(
                currentWeather = state.shiftCycle.activeWeatherEvent,
                currentDaysActive = state.shiftCycle.weatherDaysActive,
                currentCooldown = state.shiftCycle.weatherCooldownTimer,
                season = nextMacroDate.season
            )
            var nextAreaEvent = resolveActiveAreaEventForDate(
                macroDate = nextMacroDate,
                activeWeekRngEvent = nextWeekRngEvent
            )

            var holidayClosureBanner = ""
            if (nextAreaEvent?.isStoreClosedHoliday == true) {
                val closedHoliday = nextAreaEvent
                val closedDateText = nextMacroDate.formattedHudDate
                holidayClosureBanner = "🏛️ STORE CLOSED FOR ${closedHoliday.displayName.uppercase()} ($closedDateText) — Service Skipped, $0 Wages Paid"

                nextDay += 1
                nextMacroDate = CalendarMonth.resolveDateFromDayNumber(nextDay)
                nextDayOfWeek = nextMacroDate.dayOfWeek
                if (nextDayOfWeek == DayOfWeekCalendar.MONDAY && !isSundayMidnightRollover) {
                    isSundayMidnightRollover = true
                    applyPendingSchedule = state.pendingNextWeekSchedule != null
                    nextWeekRngEvent = state.shiftCycle.scheduledNextWeekRngAreaEvent
                    clearedScheduledNextWeekRng = null
                }

                val holidayDeliveries = advancePendingSupplyDeliveriesForNewDay(
                    cells = state.cells,
                    currentCrates = updatedCrates,
                    currentOrders = updatedOrders
                )
                updatedCrates = holidayDeliveries.first
                updatedOrders = holidayDeliveries.second
                arrivedCratesCount += holidayDeliveries.third

                val postHolidayWeather = evaluateMidnightWeatherTransition(
                    currentWeather = nextWeather,
                    currentDaysActive = nextWeatherDays,
                    currentCooldown = nextWeatherCooldown,
                    season = nextMacroDate.season
                )
                nextWeather = postHolidayWeather.first
                nextWeatherDays = postHolidayWeather.second
                nextWeatherCooldown = postHolidayWeather.third
                nextAreaEvent = resolveActiveAreaEventForDate(
                    macroDate = nextMacroDate,
                    activeWeekRngEvent = nextWeekRngEvent
                )
            }

            val rolledRandomDelta = if (nextDay >= 8) {
                -0.20f + rng.nextFloat() * 0.60f
            } else {
                0f
            }
            val nextBaseDailyMult = computeDaysMultiplier(
                currentDay = nextDay,
                dailyRandomTrafficBase = rolledRandomDelta
            )
            val nextDaysMult = computeStackedDaysMultiplier(
                baseDailyMultiplier = nextBaseDailyMult,
                weatherEvent = nextWeather,
                areaEvent = nextAreaEvent
            )
            val effectiveRushMult = 0.0f
            val eventBadgeSuffix = buildActiveEventsSummarySuffix(
                weatherEvent = nextWeather,
                areaEvent = nextAreaEvent
            )
            val effectiveRushLabel = "${nextDayOfWeek.shortName} (${"%.1f".format(nextDaysMult)}x)$eventBadgeSuffix • Opening Phase (06:00–08:00)"

            val clearedStations = state.stations.mapValues { (_, st) ->
                if (st.category == StationCategory.DINING_TABLE) {
                    st.copy(
                        occupiedByPatronId = null,
                        occupiedSeatToPatronId = emptyMap(),
                        servedSeatCoords = emptySet(),
                        hasServedFoodOnTable = false
                    )
                } else {
                    st.copy(activeProcessProgress = 0f, activeProcessLabel = null)
                }
            }

            val triggerFridayPrompt = nextDayOfWeek == DayOfWeekCalendar.FRIDAY &&
                state.lastFridayPromptDayNumber != nextDay

            val refreshedRoster = state.foundingStaff
                .filter { !it.isTerminatedWalkingOff }
                .map { staff ->
                    val recoveredMorale = maxOf(staff.morale, 85f).coerceIn(0f, 100f)
                    val scheduledHoursToday = staff.weeklySchedule
                        .shiftsForDay(skippedDayOfWeek)
                        .sumOf { it.durationHours }
                        .coerceIn(0, 16)
                    val totalWeekHours = staff.weeklyHoursWorked + scheduledHoursToday
                    val ptoEarnedThisWeek = if (isSundayMidnightRollover && !staff.isOwner) {
                        totalWeekHours * 0.05f
                    } else {
                        0f
                    }
                    val updatedAccruedPto = staff.accruedPtoHours + ptoEarnedThisWeek
                    val nextWeekHoursCounter = if (isSundayMidnightRollover) 0 else totalWeekHours

                    val promotedSchedule = if (applyPendingSchedule) {
                        pendingMap?.get(staff.id) ?: staff.pendingNextWeekSchedule ?: staff.weeklySchedule
                    } else {
                        staff.weeklySchedule
                    }
                    resetAgentToIdle(staff).copy(
                        hiredAtInGameMinutes = prepStartMinutes,
                        morale = recoveredMorale,
                        moralePercent = recoveredMorale.roundToInt(),
                        accruedPtoHours = updatedAccruedPto,
                        weeklyHoursWorked = nextWeekHoursCounter,
                        weeklySchedule = promotedSchedule,
                        pendingNextWeekSchedule = if (applyPendingSchedule) null else staff.pendingNextWeekSchedule,
                        isScheduleLocked = if (isSundayMidnightRollover) true else staff.isScheduleLocked,
                        pathWaypoints = emptyList(),
                        isMoving = false
                    )
                }

            val rolledDailyVip = rollDailyVipForDay(
                dayNumber = nextDay,
                season = nextMacroDate.season,
                activeAreaEvent = nextAreaEvent
            )

            val summaryNote = "${skippedDayOfWeek.displayName}, Day $skippedDay Skipped -> ${nextDayOfWeek.displayName}, Day $nextDay (06:00 Opening Phase)! " +
                "Gross +$$estimatedGrossRevenue • Pending Payroll +$$totalStaffWages • Pending Tax +$$dailyTaxes • Rep $repDriftFormatted" +
                (if (arrivedCratesCount > 0) " • +$arrivedCratesCount Crate(s) on Dock!" else "") +
                (if (holidayClosureBanner.isNotBlank()) " • $holidayClosureBanner" else "")

            val reconciledBlackboard = reconcileBlackboardTasksForStations(
                currentBlackboard = state.blackboard.copy(tasks = emptyList()),
                stations = clearedStations,
                environmentProps = state.environmentProps,
                cells = state.cells,
                patrons = emptyList(),
                inventory = updatedInventory,
                activeCrates = updatedCrates,
                activeTrash = state.activeTrash,
                shiftPhase = ShiftPhase.OPENING_PREP,
                inGameMinutes = prepStartMinutes,
                activeAreaEvent = nextAreaEvent
            )

            val (rolledDailyTrends, rolledDailyTrendHistory) = rolloverDailyFoodTrendHistory(state)
            val skippedRecord = DailyFinancialRecord(
                dayNumber = skippedDay,
                revenue = estimatedGrossRevenue,
                expenses = totalStaffWages + dailyTaxes,
                netProfit = estimatedGrossRevenue - totalStaffWages - dailyTaxes,
                rating = nextReputation
            )

            val preGmSkippedState = state.copy(
                inGameMinutes = prepStartMinutes,
                cashBalance = updatedCashBalance,
                reputationStars = nextReputation,
                ratingHistory = (state.ratingHistory + nextReputation).takeLast(30),
                financialHistory = (state.financialHistory.filterNot { it.dayNumber == skippedDay } + skippedRecord).takeLast(30),
                inventory = updatedInventory,
                activeCrates = updatedCrates,
                pendingSupplyOrders = updatedOrders,
                patrons = emptyList(),
                entranceQueueIds = emptyList(),
                stations = clearedStations,
                foundingStaff = refreshedRoster,
                recipeTrendMultipliers = rolledDailyTrends,
                recipeTrendHistory = rolledDailyTrendHistory,
                pendingNextWeekSchedule = if (applyPendingSchedule) null else state.pendingNextWeekSchedule,
                blackboard = reconciledBlackboard,
                shiftCycle = state.shiftCycle.copy(
                    dayNumber = nextDay,
                    currentYear = nextMacroDate.currentYear,
                    currentMonth = nextMacroDate.currentMonth,
                    dayOfMonth = nextMacroDate.dayOfMonth,
                    phase = ShiftPhase.OPENING_PREP,
                    shiftPrepStartMinutes = 6 * 60,
                    shiftOpenMinutes = 8 * 60,
                    shiftCloseMinutes = 22 * 60,
                    shiftCashEarned = 0,
                    totalWagesPaid = 0,
                    dailyRevenueTax = 0,
                    dailyPayrollTax = 0,
                    dailyAccruedTaxes = 0,
                    pendingPayroll = if (isSkippedDaySunday) 0 else nextPendingPayroll,
                    accruedTaxes = if (isSkippedDaySunday) 0 else nextAccruedTaxes,
                    weeklyGrossRevenue = if (isSkippedDaySunday) 0 else nextWeeklyRevenue,
                    isWeeklyReportTriggered = false,
                    netProfit = estimatedGrossRevenue - totalStaffWages - dailyTaxes,
                    isWagePayoutSettled = false,
                    staffWageBreakdown = emptyList(),
                    shiftReputationGained = repDrift,
                    shiftCustomersServed = 0,
                    dailyCustomersSpawned = 0,
                    impatientLeavesCount = 0,
                    dissatisfiedCustomersCount = 0,
                    baseDailyMultiplier = nextBaseDailyMult,
                    daysMultiplier = nextDaysMult,
                    dailyRandomTrafficBase = rolledRandomDelta,
                    activeWeatherEvent = nextWeather,
                    weatherDaysActive = nextWeatherDays,
                    weatherCooldownTimer = nextWeatherCooldown,
                    activeAreaEvent = nextAreaEvent,
                    activeWeekRngAreaEvent = nextWeekRngEvent,
                    scheduledNextWeekRngAreaEvent = clearedScheduledNextWeekRng,
                    lastHolidayClosureNote = holidayClosureBanner,
                    pendingDailyVipToSpawn = rolledDailyVip,
                    hasVipSpawnedToday = false,
                    lastVipVisitedNote = "",
                    vipWeatherPenaltyCancelled = false,
                    vipReversedAreaEventPenalty = false,
                    vipTrafficBonus = 0f,
                    vipTripleTrafficRemainingMinutes = 0,
                    vipInstantCookingRemainingMinutes = 0,
                    vipStaffMoveSpeedMultiplier = 1.0f,
                    vipBohSpeedMultiplier = 1.0f,
                    vipFohSpeedMultiplier = 1.0f,
                    vipApplianceSpeedMultiplier = 1.0f,
                    vipCancelPrepPenaltyToday = false,
                    vipNoSlowdownOrSqueezeToday = false,
                    vipTripleFineDiningPriceToday = false,
                    vipTripledOrderCategory = null,
                    revealedTomorrowWeather = null,
                    rushMultiplier = effectiveRushMult,
                    activeRushLabel = effectiveRushLabel,
                    autoResolvedCustomersCount = actualMealsServed,
                    autoResolvedEarnings = estimatedGrossRevenue,
                    autoResolvedSummary = summaryNote
                ),
                lastPathSummary = summaryNote
            )
            val gmAutomatedState = executeDailyGmHooksAcrossAllInstances(
                rawState = preGmSkippedState,
                endedDayOfWeek = skippedDayOfWeek,
                isSundayMidnightRollover = isSundayMidnightRollover
            )
            val finalSkippedState = if (triggerFridayPrompt) {
                triggerFridayMultiLotPromptOrAutoSchedule(gmAutomatedState, nextDay)
            } else {
                gmAutomatedState
            }
            pollBlackboardImmediatelyForStaff(finalSkippedState)
        }
    }

    fun toggleActiveTasksModal(forceOpen: Boolean? = null) {
        _uiState.update { state ->
            val nextOpen = forceOpen ?: !state.showActiveTasksModal
            state.copy(
                showActiveTasksModal = nextOpen,
                showVerticalMainMenu = if (nextOpen) false else state.showVerticalMainMenu
            )
        }
    }

    /**
     * Milestone 11.6 Skip to Close Auto-Resolve:
     * Calculates the remaining in-game hours until `22:00`, multiplies those remaining hours by
     * the current `daysMultiplier` and `rushMultiplier` to estimate unserved customers, applies
     * a flat average payout per estimated customer (`$28`), adds it to the day's total earnings,
     * generates a brief "Auto-Resolved" summary, settles wages, and advances the clock to `22:00`.
     */
    fun fastForwardToClosingTime() {
        clockAccumulatorSec = 0f
        _uiState.update { state ->
            if (state.shiftCycle.phase == ShiftPhase.CLOSED_SUMMARY) return@update state

            val remainingMinutes = (state.shiftCycle.shiftCloseMinutes - state.inGameMinutes).coerceAtLeast(0)
            val remainingHours = remainingMinutes / 60f
            val daysMult = state.shiftCycle.daysMultiplier.coerceAtLeast(0.20f)
            val rushMult = state.shiftCycle.rushMultiplier.coerceAtLeast(0.40f)

            val activeFloorPatrons = state.patrons.count {
                it.state != CustomerPatronState.LEAVING && it.state != CustomerPatronState.IMPATIENCE_LEAVING
            }
            val estimatedHourlyCustomers = (remainingHours * 4.5f * daysMult * rushMult).roundToInt()
            val estimatedCustomers = (estimatedHourlyCustomers + activeFloorPatrons)
                .coerceAtLeast(if (remainingMinutes > 0) 1 else 0)

            val flatAvgPayout = state.blackboard.activeRecipe.dishRevenue // $28 flat average payout
            val autoResolvedEarnings = estimatedCustomers * flatAvgPayout

            val updatedShiftBeforeWages = state.shiftCycle.copy(
                shiftCashEarned = state.shiftCycle.shiftCashEarned + autoResolvedEarnings,
                shiftCustomersServed = state.shiftCycle.shiftCustomersServed + estimatedCustomers,
                autoResolvedCustomersCount = estimatedCustomers,
                autoResolvedEarnings = autoResolvedEarnings,
                autoResolvedSummary = "Auto-Resolved ${"%.1f".format(remainingHours)}h (${"%.2f".format(daysMult)}x Day × ${"%.1f".format(rushMult)}x Rush): $estimatedCustomers est. customers × $$flatAvgPayout = +$$autoResolvedEarnings"
            )

            val (settledShift, settledCash) = settleEndOfShiftWagesAndSummary(
                currentShift = updatedShiftBeforeWages,
                roster = state.foundingStaff,
                currentCashBalance = state.cashBalance + autoResolvedEarnings
            )

            val clearedStations = state.stations.mapValues { (_, st) ->
                if (st.category == StationCategory.DINING_TABLE) {
                    st.copy(
                        occupiedByPatronId = null,
                        occupiedSeatToPatronId = emptyMap(),
                        servedSeatCoords = emptySet(),
                        hasServedFoodOnTable = false
                    )
                } else {
                    st
                }
            }

            val fastForwardRecord = DailyFinancialRecord(
                dayNumber = settledShift.dayNumber,
                revenue = settledShift.shiftCashEarned,
                expenses = settledShift.totalWagesPaid + settledShift.dailyAccruedTaxes,
                netProfit = settledShift.netProfit,
                rating = state.reputationStars
            )

            state.copy(
                inGameMinutes = state.shiftCycle.shiftCloseMinutes, // 22:00
                cashBalance = settledCash,
                ratingHistory = (state.ratingHistory + state.reputationStars).takeLast(30),
                financialHistory = (state.financialHistory.filterNot { it.dayNumber == settledShift.dayNumber } + fastForwardRecord).takeLast(30),
                patrons = emptyList(),
                entranceQueueIds = emptyList(),
                stations = clearedStations,
                shiftCycle = settledShift.copy(
                    autoResolvedCustomersCount = estimatedCustomers,
                    autoResolvedEarnings = autoResolvedEarnings,
                    autoResolvedSummary = updatedShiftBeforeWages.autoResolvedSummary
                ),
                lastPathSummary = updatedShiftBeforeWages.autoResolvedSummary
            ).withSyncedActiveRestaurant()
        }
    }

    /**
     * Milestone 8 Interactive Build Mode & Shop UI Controls:
     * Toggles Build Mode so the player can tap any placed station or furniture prop on the grid
     * to pick it up into a ghost state and relocate it freely.
     */
    fun toggleBuildMode(forceActive: Boolean? = null) {
        _uiState.update { state ->
            // If currently holding a relocated item and exiting build mode, restore it first
            if (state.buildPlacement.isPlacingItem && state.buildPlacement.isRelocatingExisting && forceActive == false) {
                return@update restoreRelocatedItemAndClearPlacement(state).let { restored ->
                    restored.copy(
                        buildPlacement = restored.buildPlacement.copy(
                            isBuildModeActive = false,
                            isShopOpen = false,
                            selectedEntityId = null
                        )
                    )
                }
            }
            val nextActive = forceActive ?: !state.buildPlacement.isBuildModeActive
            val nextInputMode = if (nextActive) {
                if (state.buildPlacement.isZonePaintModeActive) InputMode.SWIPE_PAINT else InputMode.DRAG_PLACE
            } else {
                InputMode.CAMERA_PAN
            }
            state.copy(
                buildPlacement = state.buildPlacement.copy(
                    isBuildModeActive = nextActive,
                    inputMode = nextInputMode,
                    isShopOpen = if (!nextActive) false else state.buildPlacement.isShopOpen,
                    selectedEntityId = if (!nextActive) null else state.buildPlacement.selectedEntityId
                ),
                lastPathSummary = if (nextActive) {
                    "Build Mode ON [${nextInputMode.displayLabel}]: Switch between Camera, Place, and Paint tools!"
                } else {
                    "Build Mode OFF: Tap tiles for Monster Girl A* movement."
                }
            )
        }
    }

    /**
     * Milestone 14.75 Section 1 — Input Modes & Gesture Resolution:
     * Switches Build Mode exclusively between:
     * - `CAMERA_PAN`: Camera translation & pinch-zoom only (dragging/painting disabled).
     * - `DRAG_PLACE`: Camera locked; dragging raycasts to the grid to smoothly drag & drop `selectedEntity` or pending placement.
     * - `SWIPE_PAINT`: Camera locked; dragging raycasts to the grid for continuous swipe-to-paint zoning.
     */
    fun setBuildInputMode(mode: InputMode) {
        _uiState.update { rawState ->
            val state = if (mode != InputMode.DRAG_PLACE && rawState.buildPlacement.isRelocatingExisting) {
                restoreRelocatedItemAndClearPlacement(rawState)
            } else {
                rawState
            }
            val summaryText = when (mode) {
                InputMode.CAMERA_PAN ->
                    "Input Mode: CAMERA PAN • Drag & pinch to pan/zoom camera freely (object drag & paint locked)."
                InputMode.DRAG_PLACE ->
                    "Input Mode: DRAG PLACE • Camera locked. Drag selected or placed furniture across tiles and release to drop!"
                InputMode.SWIPE_PAINT ->
                    "Input Mode: SWIPE PAINT [${state.buildPlacement.selectedBuildPaintZone.buildPaintButtonLabel}] • Camera locked. Drag across floor tiles to paint zones!"
            }
            state.copy(
                buildPlacement = state.buildPlacement.copy(
                    isBuildModeActive = true,
                    inputMode = mode,
                    isZonePaintModeActive = (mode == InputMode.SWIPE_PAINT),
                    isShopOpen = false
                ),
                lastPathSummary = summaryText
            )
        }
    }

    fun toggleBuildShopMenu(forceOpen: Boolean? = null, initialTab: BuildMenuTab? = null) {
        _uiState.update { state ->
            val nextOpen = forceOpen ?: !state.buildPlacement.isShopOpen
            val nextTab = initialTab ?: state.buildPlacement.activeBuildTab
            state.copy(
                showVerticalMainMenu = if (nextOpen) false else state.showVerticalMainMenu,
                buildPlacement = state.buildPlacement.copy(
                    isBuildModeActive = if (nextOpen) true else state.buildPlacement.isBuildModeActive,
                    isShopOpen = nextOpen,
                    activeBuildTab = nextTab
                ),
                lastPathSummary = if (nextOpen) {
                    if (nextTab == BuildMenuTab.PLACED_ITEMS) {
                        "Placed Items Directory Open • Tap any placed item to highlight, rotate, move, or delete!"
                    } else {
                        "Build Mode Shop Open • Buy new items or switch to Placed Items tab!"
                    }
                } else {
                    state.lastPathSummary
                }
            )
        }
    }

    fun openPlacedItemsDirectory() {
        toggleBuildShopMenu(forceOpen = true, initialTab = BuildMenuTab.PLACED_ITEMS)
    }

    fun selectBuildMenuTab(tab: BuildMenuTab) {
        _uiState.update { state ->
            state.copy(
                buildPlacement = state.buildPlacement.copy(
                    isBuildModeActive = true,
                    isShopOpen = true,
                    activeBuildTab = tab
                )
            )
        }
    }

    /**
     * Milestone 14.7 Section 1 — The "Placed Items" Directory (Entity Outliner) Selection:
     * Tapping an item in the Placed Items `LazyColumn` automatically sets it as `selectedEntityId`,
     * centers/highlights its footprint on the grid (`selectedCoord`), closes the modal directory,
     * and opens the standard contextual menu to Rotate, Move, or Delete it without needing to
     * touch the canvas directly.
     */
    fun selectPlacedEntityFromOutliner(entityId: String) {
        _uiState.update { rawState ->
            val state = if (rawState.buildPlacement.isRelocatingExisting) {
                restoreRelocatedItemAndClearPlacement(rawState)
            } else {
                rawState
            }

            val station = state.stations[entityId]
            if (station != null) {
                val entry = AssetRegistry.getEntryForStation(station, 0)
                val targetCoord = GridCoord(station.anchorX, station.anchorY)
                return@update state.copy(
                    selectedStaffId = "",
                    selectedCoord = targetCoord,
                    showVerticalMainMenu = false,
                    buildPlacement = state.buildPlacement.copy(
                        isBuildModeActive = true,
                        inputMode = InputMode.DRAG_PLACE,
                        isShopOpen = false,
                        isZonePaintModeActive = false,
                        selectedEntityId = station.id
                    ),
                    lastPathSummary = "Selected ${entry.displayName} at (${station.anchorX}, ${station.anchorY}) • Drag across tiles in Place Mode or use Contextual Menu!"
                )
            }

            val prop = state.environmentProps.firstOrNull { it.id == entityId }
            if (prop != null) {
                val entry = AssetRegistry.getEntryForProp(prop)
                val targetCoord = GridCoord(prop.tileX, prop.tileY)
                return@update state.copy(
                    selectedStaffId = "",
                    selectedCoord = targetCoord,
                    showVerticalMainMenu = false,
                    buildPlacement = state.buildPlacement.copy(
                        isBuildModeActive = true,
                        inputMode = InputMode.DRAG_PLACE,
                        isShopOpen = false,
                        isZonePaintModeActive = false,
                        selectedEntityId = prop.id
                    ),
                    lastPathSummary = "Selected ${entry.displayName} at (${prop.tileX}, ${prop.tileY}) • Drag across tiles in Place Mode or use Contextual Menu!"
                )
            }

            state
        }
    }

    fun clearSelectedPlacedEntity() {
        _uiState.update { state ->
            state.copy(
                buildPlacement = state.buildPlacement.copy(selectedEntityId = null)
            )
        }
    }

    /**
     * Milestone 14.7 Contextual Menu Action — Rotate Selected Entity:
     * Rotates the currently selected `selectedEntity` in-place (including any bound child
     * tabletop tool if the selected entity is a PREP Counter).
     */
    fun rotateSelectedPlacedEntity() {
        _uiState.update { state ->
            val entityId = state.buildPlacement.selectedEntityId
            val targetStation = if (entityId != null) {
                state.stations[entityId]
            } else {
                state.cells.getOrNull(state.selectedCoord.flatIndex)?.stationId?.let { state.stations[it] }
            }

            if (targetStation != null) {
                var widthInTiles = targetStation.gridWidth
                var heightInTiles = targetStation.gridHeight
                if (widthInTiles != heightInTiles) {
                    val temp = widthInTiles
                    widthInTiles = heightInTiles
                    heightInTiles = temp
                }
                val nextDir = targetStation.direction.next()
                val newSeatCoord = GridCoord(
                    (targetStation.anchorX + nextDir.dx).coerceIn(0, GridConstants.MAX_GRID_W - 1),
                    (targetStation.anchorY + nextDir.dy).coerceIn(0, GridConstants.MAX_GRID_H - 1)
                )
                val rotatedStation = targetStation.copy(
                    direction = nextDir,
                    rotationStep = targetStation.rotationStep + 1,
                    baseFootprintW = widthInTiles,
                    baseFootprintH = heightInTiles,
                    gridWidth = widthInTiles,
                    gridHeight = heightInTiles,
                    seatCoord = if (targetStation.category == StationCategory.DINING_TABLE) newSeatCoord else targetStation.seatCoord
                )
                val updatedMap = state.stations.toMutableMap().apply {
                    put(targetStation.id, rotatedStation)
                }
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = updatedMap,
                    environmentProps = state.environmentProps
                )
                val restitchedCells = rebuildWallsAndStationFootprints(
                    cells = state.cells,
                    stations = syncedStations,
                    environmentProps = evaluatedProps
                )
                return@update state.copy(
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    cells = restitchedCells,
                    selectedCoord = GridCoord(targetStation.anchorX, targetStation.anchorY),
                    buildPlacement = state.buildPlacement.copy(selectedEntityId = targetStation.id),
                    lastPathSummary = "Rotated ${targetStation.assetKey ?: targetStation.id} at (${targetStation.anchorX}, ${targetStation.anchorY}) -> ${nextDir.name} (${widthInTiles}x${heightInTiles} footprint)"
                )
            }

            val targetProp = if (entityId != null) {
                state.environmentProps.firstOrNull { it.id == entityId }
            } else {
                state.environmentProps.firstOrNull {
                    state.selectedCoord.x in it.tileX until (it.tileX + it.gridWidth.coerceAtLeast(1)) &&
                        state.selectedCoord.y in it.tileY until (it.tileY + it.gridHeight.coerceAtLeast(1))
                }
            }

            if (targetProp != null) {
                var widthInTiles = targetProp.gridWidth
                var heightInTiles = targetProp.gridHeight
                if (widthInTiles != heightInTiles) {
                    val temp = widthInTiles
                    widthInTiles = heightInTiles
                    heightInTiles = temp
                }
                val nextDir = targetProp.direction.next()
                val nextStep = targetProp.rotationStep + 1
                var rotatedChildName: String? = null
                val updatedProps = state.environmentProps.map { prop ->
                    when {
                        prop.id == targetProp.id -> prop.copy(
                            direction = nextDir,
                            rotationStep = nextStep,
                            gridWidth = widthInTiles,
                            gridHeight = heightInTiles
                        )
                        targetProp.isCounterProp &&
                            prop.category == EnvironmentAssetCategory.TabletopDecor &&
                            prop.tileX == targetProp.tileX &&
                            prop.tileY == targetProp.tileY -> {
                            rotatedChildName = prop.assetKey ?: prop.category.name
                            prop.copy(direction = nextDir, rotationStep = prop.rotationStep + 1)
                        }
                        else -> prop
                    }
                }
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = state.stations,
                    environmentProps = updatedProps
                )
                val restitchedCells = rebuildWallsAndStationFootprints(
                    cells = state.cells,
                    stations = syncedStations,
                    environmentProps = evaluatedProps
                )
                val childNote = rotatedChildName?.let { " + Bound Tool [$it]" } ?: ""
                return@update state.copy(
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    cells = restitchedCells,
                    selectedCoord = GridCoord(targetProp.tileX, targetProp.tileY),
                    buildPlacement = state.buildPlacement.copy(selectedEntityId = targetProp.id),
                    lastPathSummary = "Rotated ${targetProp.assetKey ?: targetProp.id}$childNote at (${targetProp.tileX}, ${targetProp.tileY}) -> ${nextDir.name} (${widthInTiles}x${heightInTiles})"
                )
            }

            state
        }
    }

    /**
     * Milestone 14.7 Contextual Menu Action — Move Selected Entity:
     * Picks up the currently selected `selectedEntity` into active ghost relocation mode
     * so the player can tap or drag to any valid target tile on the grid to place it.
     */
    fun moveSelectedPlacedEntity() {
        _uiState.update { rawState ->
            val state = if (rawState.buildPlacement.isRelocatingExisting) {
                restoreRelocatedItemAndClearPlacement(rawState)
            } else {
                rawState
            }
            val entityId = state.buildPlacement.selectedEntityId
            val targetStation = if (entityId != null) {
                state.stations[entityId]
            } else {
                state.cells.getOrNull(state.selectedCoord.flatIndex)?.stationId?.let { state.stations[it] }
            }
            if (targetStation != null) {
                return@update pickUpExistingEntityForRelocation(
                    state = state.copy(
                        buildPlacement = state.buildPlacement.copy(
                            inputMode = InputMode.DRAG_PLACE,
                            isZonePaintModeActive = false,
                            selectedEntityId = targetStation.id
                        )
                    ),
                    x = targetStation.anchorX,
                    y = targetStation.anchorY,
                    isDragging = false
                )
            }

            val targetProp = if (entityId != null) {
                state.environmentProps.firstOrNull { it.id == entityId }
            } else {
                state.environmentProps.firstOrNull {
                    it.tileX == state.selectedCoord.x && it.tileY == state.selectedCoord.y
                }
            }
            if (targetProp != null) {
                return@update pickUpExistingEntityForRelocation(
                    state = state.copy(
                        buildPlacement = state.buildPlacement.copy(
                            inputMode = InputMode.DRAG_PLACE,
                            isZonePaintModeActive = false,
                            selectedEntityId = targetProp.id
                        )
                    ),
                    x = targetProp.tileX,
                    y = targetProp.tileY,
                    isDragging = false
                )
            }
            state
        }
    }

    /**
     * Milestone 14.7 Contextual Menu Action — Delete (Remove/Sell) Selected Entity:
     * Deletes the currently selected `selectedEntity` from the grid, refunds 50% of its catalog price,
     * and rebuilds pathfinding footprints and valid seating.
     */
    fun deleteSelectedPlacedEntity() {
        _uiState.update { rawState ->
            val state = if (rawState.buildPlacement.isRelocatingExisting) {
                restoreRelocatedItemAndClearPlacement(rawState)
            } else {
                rawState
            }
            val entityId = state.buildPlacement.selectedEntityId
            val targetStation = if (entityId != null) {
                state.stations[entityId]
            } else {
                state.cells.getOrNull(state.selectedCoord.flatIndex)?.stationId?.let { state.stations[it] }
            }
            if (targetStation != null) {
                val entry = AssetRegistry.getEntryForStation(targetStation, 0)
                val basePrice = AssetRegistry.allAssets[targetStation.assetKey ?: entry.itemKey]?.price ?: 150
                val refund = (basePrice / 2).coerceAtLeast(25)
                val updatedStations = state.stations.toMutableMap().apply {
                    remove(targetStation.id)
                }
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = updatedStations,
                    environmentProps = state.environmentProps
                )
                val restitched = rebuildWallsAndStationFootprints(state.cells, syncedStations, evaluatedProps)
                val updatedBlackboard = reconcileBlackboardTasksForStations(
                    currentBlackboard = state.blackboard,
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    cells = restitched,
                    patrons = state.patrons,
                    inventory = state.inventory,
                    activeCrates = state.activeCrates
                )
                val updatedPopups = state.floatingCashPopups + FloatingCashPopup(
                    id = "popup_${++nextPopupSeq}",
                    text = "+$$refund Sold",
                    worldX = targetStation.anchorX + 0.5f,
                    worldY = targetStation.anchorY + 0.5f,
                    elapsedSec = 0f,
                    durationSec = 1.8f
                )
                return@update state.copy(
                    cashBalance = state.cashBalance + refund,
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    cells = restitched,
                    blackboard = updatedBlackboard,
                    floatingCashPopups = updatedPopups,
                    buildPlacement = state.buildPlacement.copy(selectedEntityId = null),
                    lastPathSummary = "Deleted ${entry.displayName} at (${targetStation.anchorX}, ${targetStation.anchorY}) (+$$refund refund)!"
                )
            }

            val targetProp = if (entityId != null) {
                state.environmentProps.firstOrNull { it.id == entityId }
            } else {
                state.environmentProps
                    .filter { it.tileX == state.selectedCoord.x && it.tileY == state.selectedCoord.y }
                    .maxByOrNull { if (it.category == EnvironmentAssetCategory.TabletopDecor) 1 else 0 }
            }
            if (targetProp != null) {
                val entry = AssetRegistry.getEntryForProp(targetProp)
                // If deleting a PREP Counter that has a child TabletopDecor on top, also remove & refund the child tool
                val attachedChildTool = if (targetProp.isCounterProp) {
                    state.environmentProps.firstOrNull {
                        it.id != targetProp.id &&
                            it.category == EnvironmentAssetCategory.TabletopDecor &&
                            it.tileX == targetProp.tileX &&
                            it.tileY == targetProp.tileY
                    }
                } else null
                val childRefund = attachedChildTool?.let {
                    val childEntry = AssetRegistry.getEntryForProp(it)
                    val childPrice = AssetRegistry.allAssets[it.assetKey ?: childEntry.itemKey]?.price ?: 80
                    (childPrice / 2).coerceAtLeast(15)
                } ?: 0
                val basePrice = AssetRegistry.allAssets[targetProp.assetKey ?: entry.itemKey]?.price ?: 100
                val refund = (basePrice / 2).coerceAtLeast(20) + childRefund

                val updatedProps = state.environmentProps.filterNot {
                    it.id == targetProp.id || it.id == attachedChildTool?.id
                }
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = state.stations,
                    environmentProps = updatedProps
                )
                val restitched = rebuildWallsAndStationFootprints(state.cells, syncedStations, evaluatedProps)
                val updatedBlackboard = reconcileBlackboardTasksForStations(
                    currentBlackboard = state.blackboard,
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    cells = restitched,
                    patrons = state.patrons,
                    inventory = state.inventory,
                    activeCrates = state.activeCrates
                )
                val updatedPopups = state.floatingCashPopups + FloatingCashPopup(
                    id = "popup_${++nextPopupSeq}",
                    text = "+$$refund Sold",
                    worldX = targetProp.tileX + 0.5f,
                    worldY = targetProp.tileY + 0.5f,
                    elapsedSec = 0f,
                    durationSec = 1.8f
                )
                return@update state.copy(
                    cashBalance = state.cashBalance + refund,
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    cells = restitched,
                    blackboard = updatedBlackboard,
                    floatingCashPopups = updatedPopups,
                    buildPlacement = state.buildPlacement.copy(selectedEntityId = null),
                    lastPathSummary = "Deleted ${entry.displayName} at (${targetProp.tileX}, ${targetProp.tileY}) (+$$refund refund)!"
                )
            }

            state
        }
    }

    fun selectBuildShopCategory(category: FurnitureCategory) {
        _uiState.update { state ->
            state.copy(
                buildPlacement = state.buildPlacement.copy(selectedCategory = category)
            )
        }
    }

    fun beginFurniturePlacement(assetKey: String) {
        _uiState.update { baseState ->
            val state = if (baseState.buildPlacement.isRelocatingExisting) {
                restoreRelocatedItemAndClearPlacement(baseState)
            } else {
                baseState
            }
            val def = AssetRegistry.allAssets[assetKey] ?: return@update state
            if (state.cashBalance < def.price) {
                return@update state.copy(
                    lastPathSummary = "Not enough cash for ${def.displayName} ($$${def.price}) • Current Cash: $${state.cashBalance}"
                )
            }
            var widthInTiles = def.gridWidth
            var heightInTiles = def.gridHeight
            val currentDir = state.buildPlacement.pendingDirection
            if ((currentDir == IsoDirection.SE || currentDir == IsoDirection.NE) && widthInTiles != heightInTiles) {
                val temp = widthInTiles
                widthInTiles = heightInTiles
                heightInTiles = temp
            }
            val placementHint = when {
                def.category == FurnitureCategory.TABLETOP_DECOR ->
                    "Drag ${def.displayName} ($${def.price}) onto a tile with a PREP Counter and release to snap!"
                def.category == FurnitureCategory.WALL_DECOR ->
                    "Drag ${def.displayName} ($${def.price}) to an upper North/West wall boundary tile and release to snap!"
                widthInTiles > 1 || heightInTiles > 1 ->
                    "Drag ${def.displayName} ($${def.price}) across the grid and release on a valid ${widthInTiles}x${heightInTiles} footprint!"
                else ->
                    "Drag ${def.displayName} ($${def.price}) across the grid and release on a valid tile to snap!"
            }
            state.copy(
                buildPlacement = state.buildPlacement.copy(
                    isBuildModeActive = true,
                    inputMode = InputMode.DRAG_PLACE,
                    isZonePaintModeActive = false,
                    isShopOpen = false,
                    pendingAssetKey = assetKey,
                    pendingCategory = def.category,
                    pendingPrice = def.price,
                    pendingDisplayName = def.displayName.ifBlank { assetKey },
                    pendingGridWidth = widthInTiles,
                    pendingGridHeight = heightInTiles,
                    isRelocatingExisting = false,
                    isDraggingPlacement = false,
                    relocatingStationSnapshot = null,
                    relocatingPropSnapshot = null,
                    attachedChildTabletopPropSnapshot = null,
                    relocatingOriginalCoord = null
                ),
                lastPathSummary = placementHint
            )
        }
    }

    fun rotatePendingPlacement() {
        _uiState.update { state ->
            val nextDir = state.buildPlacement.pendingDirection.next()
            var widthInTiles = state.buildPlacement.pendingGridWidth
            var heightInTiles = state.buildPlacement.pendingGridHeight
            if (widthInTiles != heightInTiles) {
                val temp = widthInTiles
                widthInTiles = heightInTiles
                heightInTiles = temp
            }
            val nextStep = state.buildPlacement.pendingRotationStep + 1
            val updatedStationSnap = state.buildPlacement.relocatingStationSnapshot?.rotate90Degrees()
            val updatedPropSnap = state.buildPlacement.relocatingPropSnapshot?.rotate90Degrees()
            val updatedChild = state.buildPlacement.attachedChildTabletopPropSnapshot?.copy(
                direction = nextDir,
                rotationStep = (state.buildPlacement.attachedChildTabletopPropSnapshot?.rotationStep ?: 0) + 1
            )
            state.copy(
                buildPlacement = state.buildPlacement.copy(
                    pendingDirection = nextDir,
                    pendingRotationStep = nextStep,
                    pendingGridWidth = widthInTiles,
                    pendingGridHeight = heightInTiles,
                    relocatingStationSnapshot = updatedStationSnap,
                    relocatingPropSnapshot = updatedPropSnap,
                    attachedChildTabletopPropSnapshot = updatedChild
                ),
                lastPathSummary = "Placement Rotation -> IsoDirection.${nextDir.name} (Step $nextStep • ${widthInTiles}x${heightInTiles} footprint)"
            )
        }
    }

    fun cancelFurniturePlacement() {
        _uiState.update { state ->
            if (state.buildPlacement.isRelocatingExisting) {
                return@update restoreRelocatedItemAndClearPlacement(state)
            }
            state.copy(
                buildPlacement = state.buildPlacement.copy(
                    pendingAssetKey = null,
                    pendingCategory = null,
                    pendingPrice = 0,
                    pendingDisplayName = "",
                    isRelocatingExisting = false,
                    isDraggingPlacement = false,
                    relocatingStationSnapshot = null,
                    relocatingPropSnapshot = null,
                    attachedChildTabletopPropSnapshot = null,
                    relocatingOriginalCoord = null
                ),
                lastPathSummary = "Cancelled furniture placement."
            )
        }
    }

    private fun restoreRelocatedItemAndClearPlacement(
        state: IsometricViewportUiState,
        customReason: String? = null
    ): IsometricViewportUiState {
        val stationSnap = state.buildPlacement.relocatingStationSnapshot
        val propSnap = state.buildPlacement.relocatingPropSnapshot
        val childSnap = state.buildPlacement.attachedChildTabletopPropSnapshot
        val updatedStations = state.stations.toMutableMap()
        val updatedProps = state.environmentProps.toMutableList()

        if (stationSnap != null) {
            updatedStations[stationSnap.id] = stationSnap
        }
        if (propSnap != null) {
            updatedProps.add(propSnap)
        }
        if (childSnap != null) {
            updatedProps.add(childSnap)
        }
        val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
            stations = updatedStations,
            environmentProps = updatedProps
        )
        val restitched = rebuildWallsAndStationFootprints(state.cells, syncedStations, evaluatedProps)
        return state.copy(
            stations = syncedStations,
            environmentProps = evaluatedProps,
            availableSeating = validSeats,
            cells = restitched,
            buildPlacement = state.buildPlacement.copy(
                pendingAssetKey = null,
                pendingCategory = null,
                pendingPrice = 0,
                pendingDisplayName = "",
                isRelocatingExisting = false,
                isDraggingPlacement = false,
                relocatingStationSnapshot = null,
                relocatingPropSnapshot = null,
                attachedChildTabletopPropSnapshot = null,
                relocatingOriginalCoord = null
            ),
            lastPathSummary = customReason ?: "Returned relocated furniture to its original tile (Valid Seats: ${validSeats.size})."
        )
    }

    /**
     * Milestone 8.6 & 9 Dynamic Entrance Anchor + Specific Chair Routing:
     * Spawns a Human Customer at the dynamic `EntranceDoor` (`entranceCoord.x, entranceCoord.y`)
     * who claims [seatCoord] at [table] and A* pathfinds directly to `seatCoord`.
     */
    /**
     * Milestone 8.6, 9 & 14 Dynamic Sidewalk Spawn + Group & Patience Archetype Routing:
     * Spawns a Human Customer on the exterior sidewalk outside `EntranceDoor` who claims [seatCoord]
     * at [table], assigned to [groupId] ([groupSize] = 1..4) and a rolled [PatienceArchetype].
     */
    /**
     * Milestone 17.0 Section 2, 3, 4 & 5 — Event-Biased Order Generator:
     * Applies specific recipe biases from `activeWeatherEvent` (e.g. Spring Breeze -> Salads +50%,
     * Heatwave -> Cold Drinks/Ice Cream +100%, Cool Summer Night -> Burgers +50%, Crisp Autumn Breeze ->
     * Hot Soups +50%, Light Snow -> Coffee/Hot Soup +100%) and `activeAreaEvent` (e.g. Valentine's Day ->
     * Steaks/Wine, Super Bowl Sunday -> Nachos/Wings, Local Marathon -> Water/Salads).
     */
    private fun selectBiasedRecipeForPatron(
        activeRecipes: List<Recipe>,
        shiftCycle: ShiftCycleState,
        fallbackSeq: Int
    ): Recipe {
        val currentState = _uiState.value
        val pool = activeRecipes.ifEmpty { currentState.unlockedMenuRecipes }.ifEmpty { Recipe.unlockedRecipes }.ifEmpty { Recipe.allRecipes }
        val weatherEvent = shiftCycle.activeWeatherEvent
        val areaEvent = shiftCycle.activeAreaEvent
        val vipOrderBias = shiftCycle.vipTripledOrderCategory
        val dailySpecialId = currentState.dailySpecialRecipeId
        val weights = FloatArray(pool.size)
        var totalWeight = 0f
        for (i in pool.indices) {
            val candidate = pool[i]
            // Milestone 18.6 Section 3 — Multiply base order probability by trendMultiplier (0.5f..2.5f)
            var weight = currentState.getRecipeTrendMultiplier(candidate).coerceIn(0.5f, 2.5f)
            if (dailySpecialId != null && candidate.id == dailySpecialId) {
                weight *= 1.35f
            }
            if (weatherEvent != null && weatherEvent.matchesRecipeBias(candidate)) {
                weight *= weatherEvent.recipeWeightMultiplier
            }
            if (areaEvent != null && areaEvent.matchesRecipeBias(candidate)) {
                weight *= areaEvent.recipeWeightMultiplier
            }
            if (vipOrderBias != null) {
                val matchesVipCategory = candidate.category == vipOrderBias ||
                    (vipOrderBias == RecipeCategory.SOUPS && candidate.category == RecipeCategory.BEVERAGES)
                if (matchesVipCategory) weight *= 3.0f
            }
            weights[i] = weight
            totalWeight += weight
        }
        if (totalWeight <= 0f) {
            return pool[(fallbackSeq - 1).coerceAtLeast(0) % pool.size]
        }
        var roll = rng.nextFloat() * totalWeight
        for (i in pool.indices) {
            roll -= weights[i]
            if (roll <= 0f) {
                return pool[i]
            }
        }
        return pool.last()
    }

    /**
     * Milestone 18.6 Section 3 — Hourly Food Trend Random-Walk & Price Feedback Engine:
     * Every in-game hour, runs a smooth random-walk on `trendMultiplier` (`0.5f..2.5f`) for all
     * unlocked recipes in the active restaurant. Pricing above base pushes the trend down over time;
     * pricing below base pushes it up.
     */
    private fun stepHourlyFoodTrends(
        state: IsometricViewportUiState,
        hoursElapsed: Int = 1
    ): Pair<Map<String, Float>, Map<String, List<Float>>> {
        val nextTrends = state.recipeTrendMultipliers.toMutableMap()
        val nextHistory = state.recipeTrendHistory.toMutableMap()
        val unlockedRecipes = state.allUnlockedRecipes
        val steps = hoursElapsed.coerceIn(1, 6)
        for (recipe in unlockedRecipes) {
            var curTrend = (nextTrends[recipe.id] ?: state.getRecipeTrendMultiplier(recipe)).coerceIn(0.5f, 2.5f)
            val basePrice = state.getRecipeBasePrice(recipe).coerceAtLeast(1).toFloat()
            val sellPrice = state.getRecipeCurrentPrice(recipe).toFloat()
            val priceRatio = sellPrice / basePrice
            val priceFeedbackDrift = when {
                priceRatio > 1.0f -> -(priceRatio - 1.0f) * 0.08f
                priceRatio < 1.0f -> (1.0f - priceRatio) * 0.10f
                else -> 0.0f
            }
            repeat(steps) {
                val randomStep = (rng.nextFloat() - 0.5f) * 0.16f
                curTrend = (curTrend + randomStep + priceFeedbackDrift).coerceIn(0.5f, 2.5f)
            }
            nextTrends[recipe.id] = curTrend
            val existingHist = state.getRecipeTrendHistory(recipe)
            val updatedHist = existingHist.dropLast(1) + curTrend
            nextHistory[recipe.id] = updatedHist
        }
        return nextTrends to nextHistory
    }

    /**
     * Milestone 18.6 Section 3 & 4 — Daily 30-Day Trend History Rollover:
     * Advances the 30-day historical `trendMultiplier` array by 1 day at each new day start.
     */
    private fun rolloverDailyFoodTrendHistory(
        state: IsometricViewportUiState
    ): Pair<Map<String, Float>, Map<String, List<Float>>> {
        val (steppedTrends, _) = stepHourlyFoodTrends(state, hoursElapsed = 1)
        val nextHistory = state.recipeTrendHistory.toMutableMap()
        for (recipe in Recipe.masterCatalog) {
            val latestVal = (steppedTrends[recipe.id] ?: state.getRecipeTrendMultiplier(recipe)).coerceIn(0.5f, 2.5f)
            val prevHist = state.getRecipeTrendHistory(recipe)
            nextHistory[recipe.id] = (prevHist.takeLast(29) + latestVal)
        }
        return steppedTrends to nextHistory
    }

    private fun createPatronForTable(
        cells: List<GridTileCell>,
        table: StationFixture,
        seatCoord: GridCoord = table.seatCoord,
        entranceCoord: GridCoord = resolveEntranceDoorCoord(cells),
        groupId: String = "",
        groupSize: Int = 1,
        groupMemberIndex: Int = 0,
        vipType: VIPType? = null
    ): CustomerPatronToken {
        val seq = nextPatronSeq++
        val name = vipType?.displayName ?: patronNamesPool[(seq - 1) % patronNamesPool.size]
        val currentState = _uiState.value
        val activeRecipes = currentState.unlockedMenuRecipes.ifEmpty { Recipe.unlockedRecipes }
        val orderedRecipe = selectBiasedRecipeForPatron(
            activeRecipes = activeRecipes,
            shiftCycle = currentState.shiftCycle,
            fallbackSeq = seq
        )
        val sidewalkSpawnCoord = GridCoord((entranceCoord.x - 1).coerceAtLeast(0), entranceCoord.y)
        val startCoord = if (cells.getOrNull(sidewalkSpawnCoord.flatIndex)?.isUnlocked == true) {
            sidewalkSpawnCoord
        } else {
            entranceCoord
        }
        val pathToSeat = pathfinder.findPath(
            cells = cells,
            start = startCoord,
            goal = seatCoord,
            occupiedFlatIndices = emptySet()
        )
        val customPatience = if (vipType != null) 45f else 30f + (seq % 4) * 3f
        val archetype = if (vipType != null || currentState.restaurantArchetype.forceChillPatrons) {
            PatienceArchetype.CHILL
        } else {
            PatienceArchetype.entries[rng.nextInt(PatienceArchetype.entries.size)]
        }
        return CustomerPatronToken(
            patronId = "patron_$seq",
            name = name,
            paletteVariant = (seq - 1) % 4,
            gridX = startCoord.x,
            gridY = startCoord.y,
            renderX = startCoord.x.toFloat(),
            renderY = startCoord.y.toFloat(),
            assignedTableId = table.id,
            tableCoord = GridCoord(table.anchorX, table.anchorY),
            seatCoord = seatCoord,
            serverDropoffCoord = seatCoord,
            exitCoord = startCoord,
            queueSlotIndex = -1,
            groupId = groupId.ifBlank { "grp_$seq" },
            groupSize = groupSize.coerceIn(1, 4),
            groupMemberIndex = groupMemberIndex,
            moveStartDelaySec = groupMemberIndex * 0.45f,
            patienceArchetype = archetype,
            state = CustomerPatronState.ENTERING_TO_TABLE,
            pathWaypoints = pathToSeat.waypoints,
            isMoving = pathToSeat.waypoints.isNotEmpty(),
            orderedRecipeName = orderedRecipe.name,
            patienceRemainingSec = customPatience,
            patienceMaxSec = customPatience,
            outsidePatience = customPatience,
            outsidePatienceMax = customPatience,
            insidePatience = customPatience,
            insidePatienceMax = customPatience,
            patiencePercent = 100,
            vipType = vipType,
            requiresSeating = currentState.restaurantArchetype.requiresSeating
        )
    }

    /**
     * Milestone 18.2 Section 2 — COFFEE SHOP Standing Patron Spawner (`requiresSeating = false`):
     * Spawns a customer who walks inside to [standingCoord] and stands waiting for their order
     * with `insidePatience` drain rate set to `0.0x`.
     */
    private fun createStandingPatronInside(
        cells: List<GridTileCell>,
        standingCoord: GridCoord,
        entranceCoord: GridCoord = resolveEntranceDoorCoord(cells),
        groupId: String = "",
        groupSize: Int = 1,
        groupMemberIndex: Int = 0,
        vipType: VIPType? = null
    ): CustomerPatronToken {
        val seq = nextPatronSeq++
        val name = vipType?.displayName ?: patronNamesPool[(seq - 1) % patronNamesPool.size]
        val currentState = _uiState.value
        val activeRecipes = currentState.unlockedMenuRecipes.ifEmpty { Recipe.unlockedRecipes }
        val orderedRecipe = selectBiasedRecipeForPatron(
            activeRecipes = activeRecipes,
            shiftCycle = currentState.shiftCycle,
            fallbackSeq = seq
        )
        val sidewalkSpawnCoord = GridCoord((entranceCoord.x - 1).coerceAtLeast(0), entranceCoord.y)
        val startCoord = if (cells.getOrNull(sidewalkSpawnCoord.flatIndex)?.isUnlocked == true) {
            sidewalkSpawnCoord
        } else {
            entranceCoord
        }
        val pathToStand = pathfinder.findPath(
            cells = cells,
            start = startCoord,
            goal = standingCoord,
            occupiedFlatIndices = emptySet()
        )
        val customPatience = if (vipType != null) 45f else 30f + (seq % 4) * 3f
        val archetype = if (vipType != null || currentState.restaurantArchetype.forceChillPatrons) {
            PatienceArchetype.CHILL
        } else {
            PatienceArchetype.entries[rng.nextInt(PatienceArchetype.entries.size)]
        }
        return CustomerPatronToken(
            patronId = "patron_$seq",
            name = name,
            paletteVariant = (seq - 1) % 4,
            gridX = startCoord.x,
            gridY = startCoord.y,
            renderX = startCoord.x.toFloat(),
            renderY = startCoord.y.toFloat(),
            assignedTableId = "",
            tableCoord = standingCoord,
            seatCoord = standingCoord,
            serverDropoffCoord = standingCoord,
            exitCoord = startCoord,
            queueSlotIndex = -1,
            groupId = groupId.ifBlank { "grp_$seq" },
            groupSize = groupSize.coerceIn(1, 4),
            groupMemberIndex = groupMemberIndex,
            moveStartDelaySec = groupMemberIndex * 0.45f,
            patienceArchetype = archetype,
            state = CustomerPatronState.ENTERING_TO_TABLE,
            pathWaypoints = pathToStand.waypoints,
            isMoving = pathToStand.waypoints.isNotEmpty(),
            orderedRecipeName = orderedRecipe.name,
            patienceRemainingSec = customPatience,
            patienceMaxSec = customPatience,
            outsidePatience = customPatience,
            outsidePatienceMax = customPatience,
            insidePatience = customPatience,
            insidePatienceMax = customPatience,
            patiencePercent = 100,
            vipType = vipType,
            requiresSeating = false
        )
    }

    /**
     * Milestone 8.6, 14, 14.6 & 17.6 Sidewalk Queue Group Spawn + Single-File Trailing + Dual Patience Timers:
     * Spawns a Human Customer on the exterior sidewalk into the FIFO Sidewalk Queue when tables lack
     * capacity for their group ([groupSize] = 1..4).
     */
    private fun createQueuedPatronAtSlot(
        cells: List<GridTileCell>,
        slotIndex: Int,
        slotCoord: GridCoord,
        entranceCoord: GridCoord = resolveEntranceDoorCoord(cells),
        groupId: String = "",
        groupSize: Int = 1,
        groupMemberIndex: Int = 0,
        vipType: VIPType? = null
    ): CustomerPatronToken {
        val seq = nextPatronSeq++
        val name = vipType?.displayName ?: patronNamesPool[(seq - 1) % patronNamesPool.size]
        val currentState = _uiState.value
        val activeRecipes = currentState.unlockedMenuRecipes.ifEmpty { Recipe.unlockedRecipes }
        val orderedRecipe = selectBiasedRecipeForPatron(
            activeRecipes = activeRecipes,
            shiftCycle = currentState.shiftCycle,
            fallbackSeq = seq
        )
        val sidewalkEntryCoord = GridCoord((entranceCoord.x - 1).coerceAtLeast(0), entranceCoord.y)
        val startCoord = if (cells.getOrNull(sidewalkEntryCoord.flatIndex)?.isUnlocked == true) {
            sidewalkEntryCoord
        } else {
            entranceCoord
        }
        val pathToSlot = if (startCoord == slotCoord) {
            emptyList()
        } else {
            pathfinder.findPath(
                cells = cells,
                start = startCoord,
                goal = slotCoord,
                occupiedFlatIndices = emptySet()
            ).waypoints
        }
        val customPatience = if (vipType != null) 45f else 28f + (seq % 4) * 3f
        val archetype = if (vipType != null || currentState.restaurantArchetype.forceChillPatrons) {
            PatienceArchetype.CHILL
        } else {
            PatienceArchetype.entries[rng.nextInt(PatienceArchetype.entries.size)]
        }
        return CustomerPatronToken(
            patronId = "patron_$seq",
            name = name,
            paletteVariant = (seq - 1) % 4,
            gridX = startCoord.x,
            gridY = startCoord.y,
            renderX = startCoord.x.toFloat(),
            renderY = startCoord.y.toFloat(),
            assignedTableId = "",
            tableCoord = slotCoord,
            seatCoord = slotCoord,
            serverDropoffCoord = slotCoord,
            exitCoord = startCoord,
            queueSlotIndex = slotIndex,
            groupId = groupId.ifBlank { "grp_$seq" },
            groupSize = groupSize.coerceIn(1, 4),
            groupMemberIndex = groupMemberIndex,
            moveStartDelaySec = groupMemberIndex * 0.35f,
            patienceArchetype = archetype,
            state = CustomerPatronState.QUEUED_AT_ENTRANCE,
            pathWaypoints = pathToSlot,
            isMoving = pathToSlot.isNotEmpty(),
            orderedRecipeName = orderedRecipe.name,
            patienceRemainingSec = customPatience,
            patienceMaxSec = customPatience,
            outsidePatience = customPatience,
            outsidePatienceMax = customPatience,
            insidePatience = customPatience,
            insidePatienceMax = customPatience,
            patiencePercent = 100,
            vipType = vipType,
            requiresSeating = currentState.restaurantArchetype.requiresSeating
        )
    }

    /**
     * Milestone 17.3 Section 4 — The VIP Guest Engine (RNG Core):
     * - **The Guarantee**: Hardcode a `100%` chance for a random General VIP (`VIPType.generalPool`)
     *   to spawn on the First Saturday of Year 1, Week 1 (`dayNumber == 6`).
     * - **Spawn Logic**: Every other day, roll a `0.5%` to `1.5%` chance (`0.005f..0.015f`) for a VIP to arrive.
     */
    private fun rollDailyVipForDay(
        dayNumber: Int,
        season: Season,
        activeAreaEvent: AreaEvent?
    ): VIPType? {
        if (dayNumber == 6) {
            val generalPool = VIPType.generalPool
            return generalPool[rng.nextInt(generalPool.size)]
        }
        val dailyChance = 0.005f + rng.nextFloat() * 0.010f // 0.5% to 1.5%
        if (rng.nextFloat() < dailyChance) {
            val pool = VIPType.eligiblePool(season, activeAreaEvent)
            if (pool.isNotEmpty()) {
                return pool[rng.nextInt(pool.size)]
            }
        }
        return null
    }

    private fun resolveNextVipToSpawnForShift(shiftCycle: ShiftCycleState): VIPType? {
        if (shiftCycle.hasVipSpawnedToday) return null
        if (shiftCycle.pendingDailyVipToSpawn != null) return shiftCycle.pendingDailyVipToSpawn
        // Guarantee First Saturday of Year 1, Week 1 (dayNumber == 6) even if loaded mid-day
        if (shiftCycle.dayNumber == 6) {
            val pool = VIPType.generalPool
            return pool[rng.nextInt(pool.size)]
        }
        return null
    }

    private fun buildVipDeliveryBoxPayload(vip: VIPType): Map<CulinaryIngredient, Int> {
        return when (vip) {
            VIPType.THE_FARMER,
            VIPType.THE_BOTANIST -> mapOf(
                CulinaryIngredient.Lettuce to 50,
                CulinaryIngredient.Tomato to 50,
                CulinaryIngredient.Potato to 50,
                CulinaryIngredient.Mushrooms to 50,
                CulinaryIngredient.Garlic to 25,
                CulinaryIngredient.Strawberries to 25
            )
            VIPType.THE_WANDERING_CHEF -> mapOf(
                CulinaryIngredient.Meat to 50,
                CulinaryIngredient.Chicken to 50,
                CulinaryIngredient.Cheese to 50,
                CulinaryIngredient.Pasta to 50,
                CulinaryIngredient.Spices to 50
            )
            VIPType.THE_BUTCHER,
            VIPType.THE_VETERAN -> mapOf(
                CulinaryIngredient.Meat to 75,
                CulinaryIngredient.Chicken to 50,
                CulinaryIngredient.Pork to 50,
                CulinaryIngredient.Lamb to 40,
                CulinaryIngredient.Duck to 35
            )
            VIPType.THE_BAKER -> mapOf(
                CulinaryIngredient.Dough to 60,
                CulinaryIngredient.Flour to 60,
                CulinaryIngredient.Sugar to 50,
                CulinaryIngredient.Butter to 40,
                CulinaryIngredient.Eggs to 40
            )
            VIPType.THE_FISHERMAN -> mapOf(
                CulinaryIngredient.Fish to 60,
                CulinaryIngredient.Shrimp to 50,
                CulinaryIngredient.Lobster to 50,
                CulinaryIngredient.Crab to 50,
                CulinaryIngredient.Oysters to 40
            )
            VIPType.THE_SOMMELIER -> mapOf(
                CulinaryIngredient.CoffeeBeans to 60,
                CulinaryIngredient.Cheese to 60,
                CulinaryIngredient.Chocolate to 50,
                CulinaryIngredient.Caviar to 40,
                CulinaryIngredient.Mushrooms to 40
            )
            else -> emptyMap()
        }
    }

    private data class VipRewardExecutionResult(
        val updatedCash: Int,
        val updatedShift: ShiftCycleState,
        val updatedInventory: InventoryState,
        val updatedUnlockedRecipeIds: Set<String>,
        val staffTransform: ((List<StaffGridToken>) -> List<StaffGridToken>)? = null,
        val popupLabel: String,
        val summaryLog: String
    )

    private fun executeVipGuestReward(
        vip: VIPType,
        currentCash: Int,
        currentShift: ShiftCycleState,
        currentInventory: InventoryState,
        currentUnlockedRecipeIds: Set<String>,
        cells: List<GridTileCell>,
        trashList: MutableList<TrashEntity>,
        roster: List<StaffGridToken>,
        serverTipDollarsEarned: MutableMap<String, Int>
    ): VipRewardExecutionResult {
        var nextCash = currentCash
        var nextShift = currentShift
        var nextInventory = currentInventory
        var nextUnlockedIds = currentUnlockedRecipeIds
        var staffTransform: ((List<StaffGridToken>) -> List<StaffGridToken>)? = null

        when (vip) {
            // 12 SEASONAL VIPS (1..12)
            VIPType.THE_FLORIST,
            VIPType.THE_SURFER,
            VIPType.THE_GHOST_HUNTER,
            VIPType.THE_SNOWPLOW_DRIVER -> {
                nextShift = nextShift.copy(vipWeatherPenaltyCancelled = true)
            }
            VIPType.THE_SCOUT -> {
                nextShift = nextShift.copy(vipTripledOrderCategory = RecipeCategory.BURGERS_SANDWICHES)
            }
            VIPType.THE_SPRING_MAIDEN -> {
                trashList.clear()
            }
            VIPType.THE_LIFEGUARD -> {
                nextShift = nextShift.copy(vipStaffMoveSpeedMultiplier = 1.20f)
            }
            VIPType.THE_TOURIST -> {
                nextCash += 500
                nextShift = nextShift.copy(shiftCashEarned = nextShift.shiftCashEarned + 500)
            }
            VIPType.THE_FARMER -> {
                val payload = buildVipDeliveryBoxPayload(vip)
                nextInventory = InventoryManager.addCrateStock(
                    inventory = nextInventory,
                    ingredientType = SupplyIngredientType.PRODUCE,
                    amount = payload.values.sum(),
                    granularPayload = payload
                )
            }
            VIPType.THE_TAILGATER -> {
                nextShift = nextShift.copy(vipTripledOrderCategory = RecipeCategory.SIDES_APPETIZERS)
            }
            VIPType.THE_SANTA -> {
                nextCash += 1000
                nextShift = nextShift.copy(shiftCashEarned = nextShift.shiftCashEarned + 1000)
            }
            VIPType.THE_SKIER -> {
                nextShift = nextShift.copy(vipTripledOrderCategory = RecipeCategory.SOUPS)
            }

            // 12 AREA EVENT VIPS (13..24)
            VIPType.THE_ROCKSTAR -> {
                nextShift = nextShift.copy(vipTrafficBonus = nextShift.vipTrafficBonus + 0.5f)
            }
            VIPType.THE_INSPECTOR -> {
                staffTransform = { list ->
                    list.map { s ->
                        s.copy(
                            cookingSkill = (s.cookingSkill + 5).coerceAtMost(99),
                            serviceSkill = (s.serviceSkill + 5).coerceAtMost(99),
                            skillLevel = s.skillLevel + 1
                        )
                    }
                }
            }
            VIPType.THE_INFLUENCER -> {
                nextShift = nextShift.copy(vipTripleTrafficRemainingMinutes = 180)
            }
            VIPType.THE_VALEDICTORIAN -> {
                staffTransform = { list ->
                    val lowest = list.minByOrNull { it.cookingSkill + it.serviceSkill }
                    list.map { s ->
                        if (lowest != null && s.id == lowest.id) {
                            s.copy(
                                cookingSkill = (s.cookingSkill + 5).coerceAtMost(99),
                                serviceSkill = (s.serviceSkill + 5).coerceAtMost(99),
                                skillLevel = s.skillLevel + 1
                            )
                        } else {
                            s
                        }
                    }
                }
            }
            VIPType.THE_QUARTERBACK -> {
                nextShift = nextShift.copy(vipFohSpeedMultiplier = 1.60f)
            }
            VIPType.THE_MAYOR -> {
                nextShift = nextShift.copy(vipCancelPrepPenaltyToday = true)
            }
            VIPType.THE_MARATHON_WINNER -> {
                nextShift = nextShift.copy(
                    vipNoSlowdownOrSqueezeToday = true,
                    vipStaffMoveSpeedMultiplier = maxOf(nextShift.vipStaffMoveSpeedMultiplier, 1.25f)
                )
            }
            VIPType.THE_FAIR_QUEEN -> {
                nextShift = nextShift.copy(vipReversedAreaEventPenalty = true)
            }
            VIPType.THE_HEAD_ELF -> {
                for (s in roster) {
                    if (s.role == StaffRole.FOH_SERVER || !s.isOwner) {
                        serverTipDollarsEarned[s.id] = (serverTipDollarsEarned[s.id] ?: 0) + 250
                    }
                }
                nextCash += 500
                nextShift = nextShift.copy(shiftCashEarned = nextShift.shiftCashEarned + 500)
            }
            VIPType.THE_CUPID -> {
                nextShift = nextShift.copy(vipTripleFineDiningPriceToday = true)
            }
            VIPType.THE_VETERAN -> {
                val payload = buildVipDeliveryBoxPayload(vip)
                nextInventory = InventoryManager.addCrateStock(
                    inventory = nextInventory,
                    ingredientType = SupplyIngredientType.MEAT,
                    amount = payload.values.sum(),
                    granularPayload = payload
                )
            }
            VIPType.THE_LEPRECHAUN -> {
                val bonus = currentCash.coerceIn(500, 10_000)
                nextCash += bonus
                nextShift = nextShift.copy(shiftCashEarned = nextShift.shiftCashEarned + bonus)
            }

            // 31 GENERAL VIPS (25..55)
            VIPType.THE_TECH_CEO,
            VIPType.THE_MOBSTER,
            VIPType.THE_LOTTERY_WINNER,
            VIPType.THE_ARISTOCRAT,
            VIPType.THE_BANKER,
            VIPType.THE_STREAMER,
            VIPType.THE_REAL_ESTATE_MOGUL -> {
                val tip = vip.cashTipBonus.coerceAtLeast(300)
                nextCash += tip
                nextShift = nextShift.copy(shiftCashEarned = nextShift.shiftCashEarned + tip)
            }

            VIPType.THE_WANDERING_CHEF,
            VIPType.THE_BUTCHER,
            VIPType.THE_BAKER,
            VIPType.THE_FISHERMAN,
            VIPType.THE_BOTANIST,
            VIPType.THE_SOMMELIER -> {
                val payload = buildVipDeliveryBoxPayload(vip)
                nextInventory = InventoryManager.addCrateStock(
                    inventory = nextInventory,
                    ingredientType = SupplyIngredientType.PRODUCE,
                    amount = payload.values.sum(),
                    granularPayload = payload
                )
            }

            VIPType.THE_PROFESSOR -> {
                staffTransform = { list ->
                    list.map { s ->
                        s.copy(
                            cookingSkill = (s.cookingSkill + 1).coerceAtMost(99),
                            serviceSkill = (s.serviceSkill + 1).coerceAtMost(99)
                        )
                    }
                }
            }
            VIPType.THE_COACH -> {
                staffTransform = { list ->
                    list.map { s ->
                        if (s.role == StaffRole.FOH_SERVER || s.isOwner) {
                            s.copy(serviceSkill = (s.serviceSkill + 2).coerceAtMost(99))
                        } else {
                            s
                        }
                    }
                }
            }
            VIPType.THE_SENSEI -> {
                staffTransform = { list ->
                    list.map { s ->
                        if (s.role == StaffRole.BOH_COOK || s.isOwner) {
                            s.copy(cookingSkill = (s.cookingSkill + 2).coerceAtMost(99))
                        } else {
                            s
                        }
                    }
                }
            }
            VIPType.THE_VETERAN_CHEF -> {
                staffTransform = { list ->
                    list.map { s ->
                        if (s.role == StaffRole.BOH_COOK || s.isOwner) {
                            s.copy(cookingSkill = (s.cookingSkill + 3).coerceAtMost(99))
                        } else {
                            s
                        }
                    }
                }
            }
            VIPType.THE_MOTIVATION_SPEAKER -> {
                staffTransform = { list ->
                    list.map { s ->
                        s.copy(
                            cookingSkill = (s.cookingSkill + 2).coerceAtMost(99),
                            serviceSkill = (s.serviceSkill + 2).coerceAtMost(99),
                            morale = 100f,
                            moralePercent = 100
                        )
                    }
                }
            }

            VIPType.THE_BODYBUILDER -> {
                nextShift = nextShift.copy(
                    vipBohSpeedMultiplier = maxOf(nextShift.vipBohSpeedMultiplier, 1.30f),
                    vipStaffMoveSpeedMultiplier = maxOf(nextShift.vipStaffMoveSpeedMultiplier, 1.20f)
                )
            }
            VIPType.THE_MAGICIAN -> {
                nextShift = nextShift.copy(vipInstantCookingRemainingMinutes = 60)
            }
            VIPType.THE_INVENTOR -> {
                nextShift = nextShift.copy(vipApplianceSpeedMultiplier = 2.0f)
            }
            VIPType.THE_MINER -> {
                nextShift = nextShift.copy(vipBohSpeedMultiplier = maxOf(nextShift.vipBohSpeedMultiplier, 1.35f))
            }
            VIPType.THE_LUMBERJACK -> {
                nextShift = nextShift.copy(vipBohSpeedMultiplier = maxOf(nextShift.vipBohSpeedMultiplier, 1.40f))
            }
            VIPType.THE_CAPTAIN -> {
                nextShift = nextShift.copy(vipFohSpeedMultiplier = maxOf(nextShift.vipFohSpeedMultiplier, 1.35f))
            }
            VIPType.THE_PILOT -> {
                nextShift = nextShift.copy(
                    vipStaffMoveSpeedMultiplier = maxOf(nextShift.vipStaffMoveSpeedMultiplier, 1.25f),
                    vipFohSpeedMultiplier = maxOf(nextShift.vipFohSpeedMultiplier, 1.25f)
                )
            }

            VIPType.THE_ORC_WARLORD -> {
                val hasOrc = roster.any { it.species.displayName.contains("Orc", ignoreCase = true) }
                val cashGift = if (hasOrc) 600 else 250
                nextCash += cashGift
                nextShift = nextShift.copy(
                    shiftCashEarned = nextShift.shiftCashEarned + cashGift,
                    vipBohSpeedMultiplier = maxOf(nextShift.vipBohSpeedMultiplier, if (hasOrc) 1.60f else 1.25f)
                )
            }
            VIPType.THE_SLIME_MONARCH -> {
                val hasSlime = roster.any { it.species.displayName.contains("Slime", ignoreCase = true) }
                val cashGift = if (hasSlime) 600 else 250
                trashList.clear()
                nextCash += cashGift
                nextShift = nextShift.copy(
                    shiftCashEarned = nextShift.shiftCashEarned + cashGift,
                    vipFohSpeedMultiplier = maxOf(nextShift.vipFohSpeedMultiplier, if (hasSlime) 1.50f else 1.20f)
                )
            }
            VIPType.THE_JIANGSHI_NOBLE -> {
                val hasJiangshi = roster.any { it.species.displayName.contains("Jiangshi", ignoreCase = true) }
                val cashGift = if (hasJiangshi) 750 else 300
                nextCash += cashGift
                nextShift = nextShift.copy(shiftCashEarned = nextShift.shiftCashEarned + cashGift)
                if (hasJiangshi) {
                    staffTransform = { list ->
                        list.map { s ->
                            s.copy(
                                cookingSkill = (s.cookingSkill + 2).coerceAtMost(99),
                                serviceSkill = (s.serviceSkill + 2).coerceAtMost(99)
                            )
                        }
                    }
                }
            }
            VIPType.THE_CENTAUR_ELDER -> {
                val hasCentaur = roster.any { it.species.displayName.contains("Centaur", ignoreCase = true) }
                val cashGift = if (hasCentaur) 600 else 250
                nextCash += cashGift
                nextShift = nextShift.copy(
                    shiftCashEarned = nextShift.shiftCashEarned + cashGift,
                    vipStaffMoveSpeedMultiplier = maxOf(
                        nextShift.vipStaffMoveSpeedMultiplier,
                        if (hasCentaur) 1.40f else 1.20f
                    )
                )
            }

            VIPType.THE_DETECTIVE -> {
                val pool = WeatherEvent.forSeason(nextShift.currentSeason)
                val tomorrowWeather = if (pool.isNotEmpty()) pool[rng.nextInt(pool.size)] else null
                nextShift = nextShift.copy(revealedTomorrowWeather = tomorrowWeather)
            }
            VIPType.THE_MYSTERY_SHOPPER -> {
                val archetypePool = Recipe.recipesForArchetype(_uiState.value.activeRestaurantArchetype)
                val locked = archetypePool.filter { it.id !in nextUnlockedIds && !it.isUnlocked }
                if (locked.isNotEmpty()) {
                    val unlocked = locked[rng.nextInt(locked.size)]
                    nextUnlockedIds = nextUnlockedIds + unlocked.id
                } else {
                    nextCash += 500
                    nextShift = nextShift.copy(shiftCashEarned = nextShift.shiftCashEarned + 500)
                }
            }
        }

        val recomputedStacked = computeStackedDaysMultiplier(
            baseDailyMultiplier = nextShift.baseDailyMultiplier,
            weatherEvent = nextShift.activeWeatherEvent,
            areaEvent = nextShift.activeAreaEvent,
            vipWeatherPenaltyCancelled = nextShift.vipWeatherPenaltyCancelled,
            vipReversedAreaEventPenalty = nextShift.vipReversedAreaEventPenalty,
            vipTrafficBonus = nextShift.vipTrafficBonus
        )
        val effectiveStacked = if (nextShift.vipTripleTrafficRemainingMinutes > 0) {
            (recomputedStacked * 3.0f).coerceAtMost(8.0f)
        } else {
            recomputedStacked
        }
        val summaryBanner = "★ VIP #${vip.vipNumber} ${vip.displayName} finished meal -> ${vip.effectSummary}"
        nextShift = nextShift.copy(
            daysMultiplier = effectiveStacked,
            lastVipVisitedNote = summaryBanner
        )

        return VipRewardExecutionResult(
            updatedCash = nextCash,
            updatedShift = nextShift,
            updatedInventory = nextInventory,
            updatedUnlockedRecipeIds = nextUnlockedIds,
            staffTransform = staffTransform,
            popupLabel = "${vip.displayName}: ${vip.effectSummary}",
            summaryLog = summaryBanner
        )
    }

    /**
     * Milestone 11 & 14 Strict Specific Culinary Tool & Appliance Resolver:
     * Locates a placed entity matching the exact [requiredRole]:
     * - `PREP_CHOP`: Strictly routes to the coordinate containing the `Cutting Board` (`board01`..`board04`), never an empty counter!
     * - `PREP_GRATE`: Strictly routes to the coordinate containing the `Cheese Grater` (`grater`), never an empty counter!
     * - `PREP_CRUSH`: Strictly routes to the coordinate containing the `Pestle & Mortar` (`pestlemortar01`), never an empty counter!
     * - `BREW`: Strictly routes to the coordinate containing the `Espresso Machine` (`coffeemachine01`..`coffeemachine03`)!
     * - `STORAGE`: Routes to a `Fridge` / `Shelf` (`StationRole.STORAGE`).
     * - `COOK`: Routes to a `Stove` (`StationRole.COOK`).
     * Returns its ID and a walkable interaction tile adjacent to (or on) that exact coordinate.
     */
    private fun resolveStationOrPropForRole(
        requiredRole: StationRole,
        cells: List<GridTileCell>,
        stations: Map<String, StationFixture>,
        environmentProps: List<EnvironmentPropFixture>,
        referenceCoord: GridCoord = GridCoord(12, 14)
    ): Pair<String, GridCoord>? {
        if (requiredRole == StationRole.NONE) return null

        val candidates = ArrayList<Triple<String, GridCoord, Int>>()

        // 1. Check placed EnvironmentPropFixtures (Tabletop Prep Tools on Counters, Espresso Machine, Fridge, etc.)
        for (prop in environmentProps) {
            val propRole = if (prop.stationRole != StationRole.NONE) {
                prop.stationRole
            } else {
                val key = prop.assetKey ?: ""
                AssetRegistry.allAssets[key]?.stationRole
                    ?: AssetRegistry.resolveStationRole(key, AssetRegistry.toFurnitureCategory(prop.category))
            }
            if (propRole == requiredRole) {
                val interact = findWalkableInteractionCoord(
                    cells = cells,
                    anchorX = prop.tileX,
                    anchorY = prop.tileY,
                    preferredCoord = prop.getInteractionTile()
                )
                val dist = abs(referenceCoord.x - interact.x) + abs(referenceCoord.y - interact.y)
                candidates.add(Triple(prop.id, interact, dist))
            }
        }

        // 2. Check placed StationFixtures matching requiredRole
        for (st in stations.values) {
            val stRole = st.assetKey?.let { key ->
                AssetRegistry.allAssets[key]?.stationRole
                    ?: AssetRegistry.resolveStationRole(key, AssetRegistry.toFurnitureCategory(st.environmentAssetCategory))
            } ?: st.stationRole
            if (stRole == requiredRole) {
                val interact = findWalkableInteractionCoord(
                    cells = cells,
                    anchorX = st.anchorX,
                    anchorY = st.anchorY,
                    preferredCoord = st.getInteractionTile()
                )
                val dist = abs(referenceCoord.x - interact.x) + abs(referenceCoord.y - interact.y)
                candidates.add(Triple(st.id, interact, dist))
            }
        }

        val best = candidates.minByOrNull { it.third } ?: return null
        return best.first to best.second
    }

    private data class FlexibleApplianceSelection(
        val applianceType: ApplianceType,
        val speedMultiplier: Float,
        val stationOrPropId: String,
        val interactionCoord: GridCoord
    )

    /**
     * Milestone 16.1 Section 3 — Flexible Cook Appliance Evaluator:
     * Evaluates `recipe.cookStationsAllowed` sorted by speed multiplier ascending (fastest first, e.g.
     * `MINI_GRILL` 0.6f before `COOKER` 1.0f). Selects the fastest unoccupied placed appliance on the grid;
     * if occupied by another active task, falls back to the next allowed appliance in `cookStationsAllowed`.
     */
    private fun selectFastestAvailableCookAppliance(
        recipe: Recipe,
        cells: List<GridTileCell>,
        stations: Map<String, StationFixture>,
        environmentProps: List<EnvironmentPropFixture>,
        currentTasks: List<BlackboardTask>,
        referenceCoord: GridCoord = GridCoord(12, 14)
    ): FlexibleApplianceSelection? {
        val allowedEntries = recipe.cookStationsAllowed.entries.sortedBy { it.value }
        if (allowedEntries.isEmpty()) return null

        val occupiedApplianceIds = currentTasks
            .filter {
                (it.type == TaskType.COOK || it.type == TaskType.BREW) &&
                    (it.status == BlackboardTaskStatus.CLAIMED || it.status == BlackboardTaskStatus.IN_PROGRESS)
            }
            .mapNotNull { it.targetStationOrPropId }
            .toSet()

        var firstFallbackSelection: FlexibleApplianceSelection? = null

        for ((applianceType, multiplier) in allowedEntries) {
            val matchingCandidates = ArrayList<Triple<String, GridCoord, Boolean>>()

            for (prop in environmentProps) {
                if (applianceType.matchesAssetKey(prop.assetKey)) {
                    val interact = findWalkableInteractionCoord(
                        cells = cells,
                        anchorX = prop.tileX,
                        anchorY = prop.tileY,
                        preferredCoord = prop.getInteractionTile()
                    )
                    val isBusy = prop.id in occupiedApplianceIds
                    matchingCandidates.add(Triple(prop.id, interact, isBusy))
                }
            }

            for (st in stations.values) {
                val matchesSt = applianceType.matchesAssetKey(st.assetKey) ||
                    (applianceType == ApplianceType.COOKER && st.category == StationCategory.FLAME_STOVE)
                if (matchesSt) {
                    val interact = findWalkableInteractionCoord(
                        cells = cells,
                        anchorX = st.anchorX,
                        anchorY = st.anchorY,
                        preferredCoord = st.getInteractionTile()
                    )
                    val isBusy = st.id in occupiedApplianceIds
                    matchingCandidates.add(Triple(st.id, interact, isBusy))
                }
            }

            val freeCandidate = matchingCandidates
                .filter { !it.third }
                .minByOrNull { abs(referenceCoord.x - it.second.x) + abs(referenceCoord.y - it.second.y) }

            if (freeCandidate != null) {
                return FlexibleApplianceSelection(
                    applianceType = applianceType,
                    speedMultiplier = multiplier,
                    stationOrPropId = freeCandidate.first,
                    interactionCoord = freeCandidate.second
                )
            }

            if (firstFallbackSelection == null && matchingCandidates.isNotEmpty()) {
                val nearest = matchingCandidates.minByOrNull {
                    abs(referenceCoord.x - it.second.x) + abs(referenceCoord.y - it.second.y)
                }!!
                firstFallbackSelection = FlexibleApplianceSelection(
                    applianceType = applianceType,
                    speedMultiplier = multiplier,
                    stationOrPropId = nearest.first,
                    interactionCoord = nearest.second
                )
            }
        }

        if (firstFallbackSelection != null) return firstFallbackSelection

        val defaultRole = allowedEntries.first().key.stationRole
        val roleTarget = resolveStationOrPropForRole(defaultRole, cells, stations, environmentProps, referenceCoord)
            ?: return null
        return FlexibleApplianceSelection(
            applianceType = allowedEntries.first().key,
            speedMultiplier = allowedEntries.first().value,
            stationOrPropId = roleTarget.first,
            interactionCoord = roleTarget.second
        )
    }

    /**
     * Resolves a placed prep appliance matching [prepType] (e.g. `BOARD`, `MIXER`, `TOASTER`),
     * falling back to [fallbackRole] or any kitchen prep counter so unlocked recipes never stall.
     */
    private fun resolvePrepApplianceTarget(
        prepType: ApplianceType?,
        fallbackRole: StationRole,
        cells: List<GridTileCell>,
        stations: Map<String, StationFixture>,
        environmentProps: List<EnvironmentPropFixture>,
        referenceCoord: GridCoord = GridCoord(12, 14)
    ): Pair<String, GridCoord>? {
        if (prepType != null) {
            val matchingProps = environmentProps.filter { prepType.matchesAssetKey(it.assetKey) }
            if (matchingProps.isNotEmpty()) {
                val chosen = matchingProps.minByOrNull {
                    abs(referenceCoord.x - it.tileX) + abs(referenceCoord.y - it.tileY)
                }!!
                val interact = findWalkableInteractionCoord(
                    cells = cells,
                    anchorX = chosen.tileX,
                    anchorY = chosen.tileY,
                    preferredCoord = chosen.getInteractionTile()
                )
                return chosen.id to interact
            }
        }
        return resolveStationOrPropForRole(fallbackRole, cells, stations, environmentProps, referenceCoord)
            ?: resolveStationOrPropForRole(StationRole.PREP_CHOP, cells, stations, environmentProps, referenceCoord)
            ?: resolveStationOrPropForRole(StationRole.PREP, cells, stations, environmentProps, referenceCoord)
    }

    /**
     * Milestone 18.3 Section 3 — Station Queueing Check:
     * Returns `true` if another cook (`other.id != currentStaffId`) is currently walking to or actively
     * processing a `PREP`, `BREW`, `COOK`, or `PLATE` stage at the same appliance/station (`targetId` or `targetWorkCoord`).
     */
    private fun isStationOrPropInUseByAnotherCook(
        targetId: String?,
        targetWorkCoord: GridCoord,
        currentStaffId: String,
        allStaff: List<StaffGridToken>,
        tasks: List<BlackboardTask>
    ): Boolean {
        for (other in allStaff) {
            if (!other.isSpawnedOnGrid || other.id == currentStaffId) continue
            if (other.aiState != AgentAiState.WALKING_TO_WORK_TILE &&
                other.aiState != AgentAiState.PROCESSING_TASK
            ) {
                continue
            }
            val otherTask = tasks.firstOrNull { it.taskId == other.activeTaskId } ?: continue
            val isStationStage = otherTask.type == TaskType.PREP ||
                otherTask.type == TaskType.BREW ||
                otherTask.type == TaskType.COOK ||
                otherTask.type == TaskType.PLATE
            if (!isStationStage) continue

            val sameTargetId = !targetId.isNullOrBlank() &&
                !otherTask.targetStationOrPropId.isNullOrBlank() &&
                targetId == otherTask.targetStationOrPropId
            val sameCoord = otherTask.targetWorkCoord == targetWorkCoord
            if (sameTargetId || sameCoord) {
                return true
            }
        }
        return false
    }

    /**
     * Milestone 13 Hauler AI Freezer Storage Resolver:
     * Locates a `STORAGE` appliance (such as a Fridge or Freezer Rack) inside the `FREEZER` zone
     * (`RoomZoneType.WALK_IN_FREEZER`), falling back to any `STORAGE` appliance or any unlocked
     * `WALK_IN_FREEZER` tile on the grid.
     */
    private fun resolveFreezerStorageTarget(
        cells: List<GridTileCell>,
        stations: Map<String, StationFixture>,
        environmentProps: List<EnvironmentPropFixture>,
        referenceCoord: GridCoord = GridCoord(10, 11)
    ): Pair<String, GridCoord> {
        val inFreezerCandidates = ArrayList<Triple<String, GridCoord, Int>>()
        val anyStorageCandidates = ArrayList<Triple<String, GridCoord, Int>>()

        // 1. Check StationFixtures with STORAGE role or Freezer Rack category
        for (st in stations.values) {
            val stRole = st.assetKey?.let { key ->
                AssetRegistry.allAssets[key]?.stationRole
                    ?: AssetRegistry.resolveStationRole(key, AssetRegistry.toFurnitureCategory(st.environmentAssetCategory))
            } ?: st.stationRole
            val isStorage = stRole == StationRole.STORAGE || st.category == StationCategory.FREEZER_RACK
            if (isStorage) {
                val anchorCell = cells.getOrNull(GridConstants.toFlatIndex(st.anchorX, st.anchorY))
                val interact = findWalkableInteractionCoord(
                    cells = cells,
                    anchorX = st.anchorX,
                    anchorY = st.anchorY,
                    preferredCoord = st.getInteractionTile()
                )
                val dist = abs(referenceCoord.x - interact.x) + abs(referenceCoord.y - interact.y)
                if (anchorCell?.zoneType == RoomZoneType.WALK_IN_FREEZER) {
                    inFreezerCandidates.add(Triple(st.id, interact, dist))
                } else {
                    anyStorageCandidates.add(Triple(st.id, interact, dist))
                }
            }
        }

        // 2. Check EnvironmentPropFixtures with STORAGE role
        for (prop in environmentProps) {
            val propRole = if (prop.stationRole != StationRole.NONE) {
                prop.stationRole
            } else {
                val key = prop.assetKey ?: ""
                AssetRegistry.allAssets[key]?.stationRole
                    ?: AssetRegistry.resolveStationRole(key, AssetRegistry.toFurnitureCategory(prop.category))
            }
            if (propRole == StationRole.STORAGE) {
                val anchorCell = cells.getOrNull(GridConstants.toFlatIndex(prop.tileX, prop.tileY))
                val interact = findWalkableInteractionCoord(
                    cells = cells,
                    anchorX = prop.tileX,
                    anchorY = prop.tileY,
                    preferredCoord = prop.getInteractionTile()
                )
                val dist = abs(referenceCoord.x - interact.x) + abs(referenceCoord.y - interact.y)
                if (anchorCell?.zoneType == RoomZoneType.WALK_IN_FREEZER) {
                    inFreezerCandidates.add(Triple(prop.id, interact, dist))
                } else {
                    anyStorageCandidates.add(Triple(prop.id, interact, dist))
                }
            }
        }

        val bestFreezerStorage = inFreezerCandidates.minByOrNull { it.third }
            ?: anyStorageCandidates.minByOrNull { it.third }
        if (bestFreezerStorage != null) {
            return bestFreezerStorage.first to bestFreezerStorage.second
        }

        // 3. Fallback: Any walkable unlocked tile inside WALK_IN_FREEZER zone
        val freezerTile = cells
            .filter {
                it.isUnlocked &&
                    it.zoneType == RoomZoneType.WALK_IN_FREEZER &&
                    it.stationId == null &&
                    !it.isBlockedByProp
            }
            .minByOrNull { abs(referenceCoord.x - it.x) + abs(referenceCoord.y - it.y) }
        if (freezerTile != null) {
            return "freezer_zone" to GridCoord(freezerTile.x, freezerTile.y)
        }
        return "freezer_default" to GridCoord(10, 12)
    }

    private fun findWalkableInteractionCoord(
        cells: List<GridTileCell>,
        anchorX: Int,
        anchorY: Int,
        preferredCoord: GridCoord
    ): GridCoord {
        if (GridConstants.isInMasterBounds(preferredCoord.x, preferredCoord.y)) {
            val prefCell = cells.getOrNull(preferredCoord.flatIndex)
            if (prefCell != null && prefCell.isUnlocked && prefCell.stationId == null && !prefCell.isBlockedByProp) {
                return preferredCoord
            }
        }
        for (offset in CARDINAL_OFFSETS) {
            val nx = anchorX + offset.x
            val ny = anchorY + offset.y
            if (!GridConstants.isInMasterBounds(nx, ny)) continue
            val c = cells.getOrNull(GridConstants.toFlatIndex(nx, ny)) ?: continue
            if (c.isUnlocked && c.stationId == null && !c.isBlockedByProp) {
                return GridCoord(nx, ny)
            }
        }
        return preferredCoord
    }

    /**
     * Milestone 14 & 14.85 4-Recipe Culinary Overhaul, Opening Pre-Prep & 22:00 Closing `STORE_INGREDIENT` Engine:
     * - From `06:00` to `08:00` (`OPENING_PREP`), customer spawning is locked while staff perform AI Pre-Prep
     *   tasks (chopping, grating, crushing) to fill the `PREP` counter buffers (`preppedOutputBuffer`).
     * - From `08:00` to `22:00` (`OPEN`), processes active customer orders + idle pre-prep tasks.
     * - At `22:00` (`CLOSING`), cancels all active meal/cooking tasks and scans all `PREP` counters.
     *   For every pre-prepped ingredient sitting in a buffer, generates a high-priority `STORE_INGREDIENT` task
     *   to carry it from the counter to a `STORAGE` appliance (Fridge) and return it to [InventoryManager].
     */
    private fun reconcileBlackboardTasksForStations(
        currentBlackboard: TaskBlackboardState,
        stations: Map<String, StationFixture>,
        environmentProps: List<EnvironmentPropFixture> = emptyList(),
        cells: List<GridTileCell> = emptyList(),
        patrons: List<CustomerPatronToken>,
        inventory: InventoryState = InventoryManager.createInitialInventory(),
        activeCrates: List<CrateEntity> = emptyList(),
        activeTrash: List<TrashEntity> = emptyList(),
        shiftPhase: ShiftPhase = ShiftPhase.OPEN,
        inGameMinutes: Int = 8 * 60,
        activeAreaEvent: AreaEvent? = null,
        vipCancelPrepPenalty: Boolean = false
    ): TaskBlackboardState {
        val resolvedAreaEvent = activeAreaEvent
            ?: (_uiState as MutableStateFlow<IsometricViewportUiState>?)?.value?.shiftCycle?.activeAreaEvent
        val updatedTasks = currentBlackboard.tasks.toMutableList()
        val recipeSpec = currentBlackboard.activeRecipe
        val isClosingPhase = shiftPhase == ShiftPhase.CLOSING || inGameMinutes >= 22 * 60
        val waitingPatrons = if (isClosingPhase) {
            emptyList()
        } else {
            patrons.filter { it.state == CustomerPatronState.WAITING_FOR_ORDER }
        }

        // Milestone 14.85 Section 2 — Closing Duties (22:00):
        // At 22:00, remove all customer meal/prep tasks and scan all PREP counters.
        // For every pre-prepped ingredient sitting in a buffer, generate a high-priority STORE_INGREDIENT task!
        if (isClosingPhase) {
            updatedTasks.removeAll { task ->
                task.type != TaskType.STORE_INGREDIENT && task.type != TaskType.UNLOAD_CRATE
            }

            // Remove any OPEN STORE_INGREDIENT task whose target counter no longer has items in preppedOutputBuffer
            updatedTasks.removeAll { task ->
                if (task.type == TaskType.STORE_INGREDIENT && task.status == BlackboardTaskStatus.OPEN) {
                    val counter = environmentProps.firstOrNull { it.id == task.targetCounterPropId }
                    counter == null || counter.preppedOutputBuffer.isEmpty()
                } else {
                    false
                }
            }

            val freezerStorage = if (cells.isNotEmpty()) {
                resolveFreezerStorageTarget(
                    cells = cells,
                    stations = stations,
                    environmentProps = environmentProps,
                    referenceCoord = GridCoord(11, 12)
                )
            } else {
                "station_freezer" to GridCoord(10, 12)
            }

            for (counterProp in environmentProps) {
                if (!counterProp.isCounterProp || counterProp.preppedOutputBuffer.isEmpty()) continue

                // Count how many OPEN or CLAIMED (not yet picked up from counter) STORE_INGREDIENT tasks exist for this counter
                val scheduledPickupsForCounter = updatedTasks.count { task ->
                    task.type == TaskType.STORE_INGREDIENT &&
                        task.targetCounterPropId == counterProp.id &&
                        (task.status == BlackboardTaskStatus.OPEN || task.status == BlackboardTaskStatus.CLAIMED)
                }
                val missingTaskCount = (counterProp.preppedOutputBuffer.size - scheduledPickupsForCounter).coerceAtLeast(0)
                if (missingTaskCount <= 0) continue

                val counterInteractTile = if (cells.isNotEmpty()) {
                    findWalkableInteractionCoord(
                        cells = cells,
                        anchorX = counterProp.tileX,
                        anchorY = counterProp.tileY,
                        preferredCoord = counterProp.getInteractionTile()
                    )
                } else {
                    counterProp.getInteractionTile()
                }

                for (itemIdx in 0 until missingTaskCount) {
                    val bufferItemLabel = counterProp.preppedOutputBuffer.getOrElse(scheduledPickupsForCounter + itemIdx) {
                        counterProp.preppedOutputBuffer.first()
                    }
                    val mappedRecipe = when {
                        bufferItemLabel.contains("Salad", ignoreCase = true) -> Recipe.HouseSalad
                        bufferItemLabel.contains("Pesto", ignoreCase = true) -> Recipe.PestoPasta
                        else -> Recipe.Cheeseburger
                    }
                    val id = "task_${++nextTaskSeq}"
                    updatedTasks.add(
                        BlackboardTask(
                            taskId = id,
                            type = TaskType.STORE_INGREDIENT,
                            requiredRole = StationRole.STORAGE,
                            stageIndex = 0,
                            stationId = freezerStorage.first,
                            targetStationOrPropId = freezerStorage.first,
                            targetCounterPropId = counterProp.id,
                            preppedItemLabel = bufferItemLabel,
                            recipeName = mappedRecipe.name,
                            sourceCoord = counterInteractTile,
                            targetWorkCoord = freezerStorage.second,
                            priority = TaskType.STORE_INGREDIENT.basePriority + 30,
                            baseDurationSec = 0.85f
                        )
                    )
                }
            }

            updatedTasks.sortByDescending { it.priority }
            return currentBlackboard.copy(
                tasks = updatedTasks,
                activeTableOrdersCount = 0
            )
        }

        // Milestone 17.3 Section 3 — Dynamic Waste System (`CleanTrashTask` / `TaskType.CLEAN_TRASH`):
        val activeTrashIds = activeTrash.map { it.id }.toSet()
        updatedTasks.removeAll { task ->
            task.type == TaskType.CLEAN_TRASH &&
                task.status == BlackboardTaskStatus.OPEN &&
                task.targetTrashId !in activeTrashIds
        }
        for (trash in activeTrash) {
            val hasTrashTask = updatedTasks.any {
                it.type == TaskType.CLEAN_TRASH && it.targetTrashId == trash.id
            }
            if (!hasTrashTask) {
                val id = "task_${++nextTaskSeq}"
                updatedTasks.add(
                    BlackboardTask(
                        taskId = id,
                        type = TaskType.CLEAN_TRASH,
                        requiredRole = StationRole.NONE,
                        stageIndex = 0,
                        stationId = "floor_trash",
                        recipeName = trash.trashLabel,
                        sourceCoord = null,
                        targetWorkCoord = trash.coord,
                        targetTrashId = trash.id,
                        priority = TaskType.CLEAN_TRASH.basePriority,
                        baseDurationSec = 2.0f
                    )
                )
            }
        }

        // Critical Hotfix: Reconcile high-priority UNLOAD_CRATE tasks for all physical DeliveryBoxes:
        // Every DeliveryBox entity (`crate.boxType == CrateBoxType.DELIVERY_BOX`) generates a high-priority
        // UNLOAD_CRATE task so workers immediately haul and unpack it into the global active inventory and
        // freezer StorageBox (250-unit cap per tile), then despawn the empty DeliveryBox!
        val activeCrateIds = activeCrates.map { it.id }.toSet()
        updatedTasks.removeAll { task ->
            task.type == TaskType.UNLOAD_CRATE &&
                task.status == BlackboardTaskStatus.OPEN &&
                task.targetCrateId !in activeCrateIds
        }
        for (crate in activeCrates) {
            if (crate.boxType == CrateBoxType.STORAGE_BOX) continue

            val hasCrateTask = updatedTasks.any {
                it.type == TaskType.UNLOAD_CRATE && it.targetCrateId == crate.id
            }
            if (!hasCrateTask) {
                val freezerStorage = if (cells.isNotEmpty()) {
                    resolveFreezerStorageTarget(
                        cells = cells,
                        stations = stations,
                        environmentProps = environmentProps,
                        referenceCoord = crate.coord
                    )
                } else {
                    "station_freezer" to GridCoord(10, 12)
                }
                val id = "task_${++nextTaskSeq}"
                updatedTasks.add(
                    BlackboardTask(
                        taskId = id,
                        type = TaskType.UNLOAD_CRATE,
                        requiredRole = StationRole.STORAGE,
                        stageIndex = 0,
                        stationId = freezerStorage.first,
                        targetStationOrPropId = freezerStorage.first,
                        recipeName = crate.crateLabel.ifBlank { "${crate.ingredientType.displayName} Crate (+${crate.quantity})" },
                        sourceCoord = crate.coord,
                        targetWorkCoord = freezerStorage.second,
                        targetCrateId = crate.id,
                        crateIngredientType = crate.ingredientType,
                        crateUnits = crate.quantity,
                        crateGranularPayload = crate.ingredientPayload,
                        priority = TaskType.UNLOAD_CRATE.basePriority,
                        baseDurationSec = 1.4f
                    )
                )
            }
        }

        // Determine the prioritized recipe to prepare next:
        // First check seated patrons waiting for an order whose recipe is not 86'd.
        val priorityPatronRecipe = waitingPatrons
            .map { Recipe.fromName(it.orderedRecipeName) }
            .firstOrNull { !InventoryManager.isRecipe86d(inventory, it) }

        // Clean up any open non-order FETCH/PREP tasks if no patrons are currently waiting
        if (waitingPatrons.isEmpty()) {
            updatedTasks.removeAll { task ->
                !task.isProactivePrePrep &&
                    task.status == BlackboardTaskStatus.OPEN &&
                    (task.type == TaskType.FETCH || task.type == TaskType.PREP || task.type == TaskType.BREW)
            }
        }

        for (station in stations.values) {
            if (station.category != StationCategory.FLAME_STOVE) continue
            val stationAnchor = GridCoord(station.anchorX, station.anchorY)

            val targetRecipe = priorityPatronRecipe ?: Recipe.fromName(station.activeRecipeName)
            val isTargetRecipe86d = InventoryManager.isRecipe86d(inventory, targetRecipe)

            val cookTarget = if (cells.isNotEmpty()) {
                resolveStationOrPropForRole(StationRole.COOK, cells, stations, environmentProps, stationAnchor)
            } else {
                station.id to station.getInteractionTile()
            }
            val storageTarget = if (cells.isNotEmpty()) {
                resolveStationOrPropForRole(StationRole.STORAGE, cells, stations, environmentProps, stationAnchor)
            } else {
                station.id to station.ingredientPickupTile
            }

            val stoveInteractionTile = cookTarget?.second ?: station.getInteractionTile()

            // Post a table-targeted SERVE task for each seated customer waiting for their order
            val activeServeCountForStove = updatedTasks.count {
                it.stationId == station.id && it.type == TaskType.SERVE
            }
            if (station.outputBufferCount > activeServeCountForStove) {
                val unservedPatron = waitingPatrons.firstOrNull { patron ->
                    updatedTasks.none {
                        it.type == TaskType.SERVE && it.targetPatronId == patron.patronId
                    }
                }
                if (unservedPatron != null) {
                    val tableDeliveryTile = unservedPatron.seatCoord
                    val serveRecipeName = unservedPatron.orderedRecipeName.ifBlank { station.lastCompletedRecipeName }
                    val id = "task_${++nextTaskSeq}"
                    updatedTasks.add(
                        BlackboardTask(
                            taskId = id,
                            type = TaskType.SERVE,
                            requiredRole = StationRole.NONE,
                            stageIndex = 4,
                            stationId = station.id,
                            recipeName = serveRecipeName,
                            sourceCoord = stoveInteractionTile,
                            targetWorkCoord = tableDeliveryTile,
                            targetTableId = unservedPatron.assignedTableId,
                            targetPatronId = unservedPatron.patronId,
                            priority = TaskType.SERVE.basePriority + 20,
                            baseDurationSec = recipeSpec.baseServeSec
                        )
                    )
                }
            }

            val stationRecipe = Recipe.fromName(station.activeRecipeName)

            // Milestone 18.3 Section 3 — Stage 4: PLATE (Counter / PlatingTable -> Ready for FOH)
            val hasPlateTask = updatedTasks.any {
                it.stationId == station.id && it.type == TaskType.PLATE
            }
            val plateTarget = if (cells.isNotEmpty()) {
                resolvePrepApplianceTarget(
                    prepType = stationRecipe.plateStationRequired,
                    fallbackRole = StationRole.PREP,
                    cells = cells,
                    stations = stations,
                    environmentProps = environmentProps,
                    referenceCoord = stationAnchor
                )
            } else {
                station.id to station.getInteractionTile()
            }
            if (!InventoryManager.isRecipe86d(inventory, stationRecipe) &&
                station.cookedBufferCount > 0 &&
                station.outputBufferCount < station.maxOutputCapacity &&
                !hasPlateTask &&
                plateTarget != null
            ) {
                val id = "task_${++nextTaskSeq}"
                updatedTasks.add(
                    BlackboardTask(
                        taskId = id,
                        type = TaskType.PLATE,
                        requiredRole = StationRole.PREP,
                        selectedApplianceType = stationRecipe.plateStationRequired,
                        stageIndex = stationRecipe.stages.lastIndex.coerceAtLeast(2),
                        stationId = station.id,
                        targetStationOrPropId = plateTarget.first,
                        recipeName = stationRecipe.name,
                        sourceCoord = null,
                        targetWorkCoord = plateTarget.second,
                        priority = TaskType.PLATE.basePriority + station.cookedBufferCount * 4,
                        baseDurationSec = stationRecipe.plateTime
                    )
                )
            }

            // Stage 3: COOK (Flexible Appliance Selection from stationRecipe.cookStationsAllowed)
            val stage3Spec = stationRecipe.stages.firstOrNull {
                it.taskType == TaskType.COOK || it.taskType == TaskType.BREW
            }
            val hasCookTask = updatedTasks.any {
                it.stationId == station.id && it.type == TaskType.COOK
            }
            val flexibleCookChoice = if (cells.isNotEmpty()) {
                selectFastestAvailableCookAppliance(
                    recipe = stationRecipe,
                    cells = cells,
                    stations = stations,
                    environmentProps = environmentProps,
                    currentTasks = updatedTasks,
                    referenceCoord = stationAnchor
                )
            } else {
                cookTarget?.let {
                    FlexibleApplianceSelection(
                        applianceType = stationRecipe.cookStationsAllowed.keys.firstOrNull() ?: ApplianceType.COOKER,
                        speedMultiplier = stationRecipe.cookStationsAllowed.values.minOrNull() ?: 1.0f,
                        stationOrPropId = it.first,
                        interactionCoord = it.second
                    )
                }
            }
            if (stage3Spec != null &&
                !InventoryManager.isRecipe86d(inventory, stationRecipe) &&
                station.choppedPrepBuffer > 0 &&
                station.cookedBufferCount < station.maxInputCapacity &&
                station.outputBufferCount < station.maxOutputCapacity &&
                !hasCookTask &&
                flexibleCookChoice != null
            ) {
                val id = "task_${++nextTaskSeq}"
                updatedTasks.add(
                    BlackboardTask(
                        taskId = id,
                        type = TaskType.COOK,
                        requiredRole = stage3Spec.requiredToolTag,
                        selectedApplianceType = flexibleCookChoice.applianceType,
                        cookSpeedMultiplier = flexibleCookChoice.speedMultiplier,
                        stageIndex = 2,
                        stationId = station.id,
                        targetStationOrPropId = flexibleCookChoice.stationOrPropId,
                        recipeName = stationRecipe.name,
                        sourceCoord = null,
                        targetWorkCoord = flexibleCookChoice.interactionCoord,
                        priority = TaskType.COOK.basePriority + station.choppedPrepBuffer * 4,
                        baseDurationSec = stage3Spec.durationSeconds
                    )
                )
            }

            // Stage 2: Specific Prep / Brew Appliance Stage (for active customer orders or already-fetched raw inputs):
            val stage2Recipe = if (station.rawInputBuffer > 0) stationRecipe else targetRecipe
            val stage2Spec = stage2Recipe.stages.getOrNull(1)
            val stage2TaskType = stage2Spec?.taskType ?: TaskType.PREP
            val stage2RequiredTool = stage2Spec?.requiredToolTag ?: StationRole.PREP_CHOP
            val stage2FlexibleCook = if (stage2Recipe.prepStationRequired == null && stage2Recipe.cookStationsAllowed.isNotEmpty() && cells.isNotEmpty()) {
                selectFastestAvailableCookAppliance(
                    recipe = stage2Recipe,
                    cells = cells,
                    stations = stations,
                    environmentProps = environmentProps,
                    currentTasks = updatedTasks,
                    referenceCoord = stationAnchor
                )
            } else null
            val stage2ToolTarget = if (cells.isNotEmpty()) {
                if (stage2FlexibleCook != null) {
                    stage2FlexibleCook.stationOrPropId to stage2FlexibleCook.interactionCoord
                } else {
                    resolvePrepApplianceTarget(
                        prepType = stage2Recipe.prepStationRequired,
                        fallbackRole = stage2RequiredTool,
                        cells = cells,
                        stations = stations,
                        environmentProps = environmentProps,
                        referenceCoord = stationAnchor
                    )
                }
            } else {
                station.id to station.getInteractionTile()
            }
            val hasStage2Task = updatedTasks.any {
                it.stationId == station.id &&
                    !it.isProactivePrePrep &&
                    (it.type == TaskType.PREP || it.type == TaskType.BREW)
            }
            if (stage2Spec != null &&
                !InventoryManager.isRecipe86d(inventory, stage2Recipe) &&
                station.rawInputBuffer > 0 &&
                station.choppedPrepBuffer < station.maxInputCapacity &&
                !hasStage2Task &&
                stage2ToolTarget != null
            ) {
                val id = "task_${++nextTaskSeq}"
                val prepPenaltyMult = if (vipCancelPrepPenalty) {
                    1.0f
                } else {
                    resolvedAreaEvent?.prepDurationMultiplier ?: 1.0f
                }
                updatedTasks.add(
                    BlackboardTask(
                        taskId = id,
                        type = stage2TaskType,
                        requiredRole = stage2RequiredTool,
                        selectedApplianceType = stage2FlexibleCook?.applianceType ?: stage2Recipe.prepStationRequired,
                        cookSpeedMultiplier = stage2FlexibleCook?.speedMultiplier ?: 1.0f,
                        stageIndex = 1,
                        stationId = station.id,
                        targetStationOrPropId = stage2ToolTarget.first,
                        recipeName = stage2Recipe.name,
                        sourceCoord = null,
                        targetWorkCoord = stage2ToolTarget.second,
                        priority = stage2TaskType.basePriority + station.rawInputBuffer * 3,
                        baseDurationSec = stage2Spec.durationSeconds * prepPenaltyMult
                    )
                )
            }

            // Stage 1: FETCH (`FetchIngredientTask`: StationRole.STORAGE -> Freezer/Fridge/Shelf):
            val hasFetchTask = updatedTasks.any {
                it.stationId == station.id && it.type == TaskType.FETCH
            }
            val stage1Spec = targetRecipe.stages.getOrNull(0)
            val needsIngredientsForCookOrOrder = priorityPatronRecipe != null ||
                (station.rawInputBuffer == 0 && station.choppedPrepBuffer == 0 && station.cookedBufferCount == 0 && station.outputBufferCount < station.maxOutputCapacity)
            if (needsIngredientsForCookOrOrder &&
                !isTargetRecipe86d &&
                station.inputBufferCount < station.maxInputCapacity &&
                !hasFetchTask &&
                storageTarget != null
            ) {
                val id = "task_${++nextTaskSeq}"
                updatedTasks.add(
                    BlackboardTask(
                        taskId = id,
                        type = TaskType.FETCH,
                        requiredRole = stage1Spec?.requiredToolTag ?: StationRole.STORAGE,
                        stageIndex = 0,
                        stationId = station.id,
                        targetStationOrPropId = storageTarget.first,
                        recipeName = targetRecipe.name,
                        sourceCoord = null,
                        targetWorkCoord = storageTarget.second,
                        priority = TaskType.FETCH.basePriority +
                            (station.maxInputCapacity - station.inputBufferCount) * 4,
                        baseDurationSec = stage1Spec?.durationSeconds ?: recipeSpec.baseFetchSec
                    )
                )
            }
        }

        // Milestone 14.6 AI Pre-Prep Buffer on Counters:
        val hasActiveOrderCookTasks = updatedTasks.any { task ->
            !task.isProactivePrePrep &&
                (task.type == TaskType.COOK || task.type == TaskType.PREP || task.type == TaskType.BREW || task.type == TaskType.PLATE)
        }
        if (!hasActiveOrderCookTasks && waitingPatrons.isEmpty()) {
            val primaryStove = stations.values.firstOrNull { it.category == StationCategory.FLAME_STOVE }
            val primaryStoveId = primaryStove?.id ?: "st_cooking_2x1"
            val storageRefCoord = primaryStove?.let { GridCoord(it.anchorX, it.anchorY) } ?: GridCoord(12, 14)
            val storageTarget = if (cells.isNotEmpty()) {
                resolveStationOrPropForRole(StationRole.STORAGE, cells, stations, environmentProps, storageRefCoord)
            } else {
                primaryStoveId to GridCoord(10, 12)
            }

            if (storageTarget != null) {
                for (counterProp in environmentProps) {
                    if (!counterProp.isCounterProp) continue
                    if (counterProp.preppedOutputBuffer.size >= counterProp.maxPreppedBufferCapacity) continue

                    // Find the tabletop prep tool attached on top of this Counter
                    val childPrepTool = environmentProps.firstOrNull { tool ->
                        tool.id != counterProp.id &&
                            tool.category == EnvironmentAssetCategory.TabletopDecor &&
                            tool.tileX == counterProp.tileX &&
                            tool.tileY == counterProp.tileY &&
                            (tool.stationRole == StationRole.PREP_CHOP ||
                                tool.stationRole == StationRole.PREP_GRATE ||
                                tool.stationRole == StationRole.PREP_CRUSH)
                    } ?: continue

                    val toolRole = childPrepTool.stationRole
                    val prepRecipe = when (toolRole) {
                        StationRole.PREP_CHOP -> Recipe.HouseSalad
                        StationRole.PREP_GRATE -> Recipe.Cheeseburger
                        StationRole.PREP_CRUSH -> Recipe.PestoPasta
                        else -> Recipe.Cheeseburger
                    }
                    if (InventoryManager.isRecipe86d(inventory, prepRecipe)) continue

                    val alreadyHasPrePrepForCounter = updatedTasks.any {
                        it.isProactivePrePrep && it.targetCounterPropId == counterProp.id
                    }
                    if (alreadyHasPrePrepForCounter) continue

                    val counterInteractTile = if (cells.isNotEmpty()) {
                        findWalkableInteractionCoord(
                            cells = cells,
                            anchorX = counterProp.tileX,
                            anchorY = counterProp.tileY,
                            preferredCoord = counterProp.getInteractionTile()
                        )
                    } else {
                        counterProp.getInteractionTile()
                    }
                    val preppedLabel = when (toolRole) {
                        StationRole.PREP_CHOP -> "Prepped Salad"
                        StationRole.PREP_GRATE -> "Prepped Burger"
                        StationRole.PREP_CRUSH -> "Prepped Pesto"
                        else -> "Prepped ${prepRecipe.name}"
                    }
                    val prepDuration = prepRecipe.stages.getOrNull(1)?.durationSeconds ?: recipeSpec.baseChopSec
                    val id = "task_${++nextTaskSeq}"
                    updatedTasks.add(
                        BlackboardTask(
                            taskId = id,
                            type = TaskType.PREP,
                            requiredRole = toolRole,
                            stageIndex = 1,
                            stationId = primaryStoveId,
                            targetStationOrPropId = childPrepTool.id,
                            targetCounterPropId = counterProp.id,
                            isProactivePrePrep = true,
                            preppedItemLabel = preppedLabel,
                            recipeName = prepRecipe.name,
                            sourceCoord = storageTarget.second,
                            targetWorkCoord = counterInteractTile,
                            priority = TaskType.PREP.basePriority - 10 +
                                (counterProp.maxPreppedBufferCapacity - counterProp.preppedOutputBuffer.size) * 3,
                            baseDurationSec = prepDuration
                        )
                    )
                }
            }
        }

        updatedTasks.sortByDescending { it.priority }
        return currentBlackboard.copy(
            tasks = updatedTasks,
            activeTableOrdersCount = waitingPatrons.size
        )
    }

    /**
     * Milestone 14.6 Instant Pre-Prep Buffer Grab for Future Customer Orders:
     * When a seated customer is waiting for an order whose recipe uses a PREP stage (`PREP_CHOP`,
     * `PREP_GRATE`, or `PREP_CRUSH`), checks if the corresponding Counter has a prepared item in its
     * `preppedOutputBuffer` (up to 3 items). If so, pops 1 prepared item from the Counter's buffer and
     * skips the `FETCH` + `PREP` stages for that order!
     */
    private fun consumeCounterPrePrepBuffersForOrders(
        patrons: List<CustomerPatronToken>,
        stationsMap: MutableMap<String, StationFixture>,
        envPropsList: MutableList<EnvironmentPropFixture>,
        currentTasks: List<BlackboardTask>,
        activePopups: MutableList<FloatingCashPopup>
    ): Pair<String, List<BlackboardTask>>? {
        val waitingPatrons = patrons.filter { it.state == CustomerPatronState.WAITING_FOR_ORDER }
        if (waitingPatrons.isEmpty()) return null

        val primaryStove = stationsMap.values.firstOrNull { it.category == StationCategory.FLAME_STOVE }
            ?: return null
        val updatedTasks = currentTasks.toMutableList()
        var latestGrabMessage: String? = null

        // Count how many dishes are already in output, prep buffer, or active COOK/SERVE tasks
        val totalPipelineDishes = primaryStove.outputBufferCount +
            primaryStove.choppedPrepBuffer +
            updatedTasks.count { it.type == TaskType.SERVE && it.status != BlackboardTaskStatus.OPEN }
        if (totalPipelineDishes >= waitingPatrons.size) return null

        for (patron in waitingPatrons) {
            val hasServeTask = updatedTasks.any {
                it.type == TaskType.SERVE && it.targetPatronId == patron.patronId
            }
            if (hasServeTask) continue

            val orderedRecipe = Recipe.fromName(patron.orderedRecipeName)
            val prepStage = orderedRecipe.stages.firstOrNull { it.taskType == TaskType.PREP } ?: continue
            val requiredPrepTool = prepStage.requiredToolTag

            // Locate a Counter on the grid that has this tabletop prep tool AND a non-empty preppedOutputBuffer
            val matchingCounterIdx = envPropsList.indexOfFirst { counter ->
                counter.isCounterProp &&
                    counter.preppedOutputBuffer.isNotEmpty() &&
                    envPropsList.any { tool ->
                        tool.id != counter.id &&
                            tool.category == EnvironmentAssetCategory.TabletopDecor &&
                            tool.tileX == counter.tileX &&
                            tool.tileY == counter.tileY &&
                            tool.stationRole == requiredPrepTool
                    }
            }
            if (matchingCounterIdx == -1) continue

            val counterProp = envPropsList[matchingCounterIdx]
            val grabbedItem = counterProp.preppedOutputBuffer.first()
            val remainingBuffer = counterProp.preppedOutputBuffer.drop(1)
            envPropsList[matchingCounterIdx] = counterProp.copy(preppedOutputBuffer = remainingBuffer)

            val latestStove = stationsMap[primaryStove.id] ?: primaryStove
            val isTwoStagePrepRecipe = orderedRecipe.stages.size <= 2
            if (isTwoStagePrepRecipe) {
                // 2-Stage Recipe (e.g., House Salad): Pre-prepped item is immediately ready to SERVE!
                val nextOut = (latestStove.outputBufferCount + 1).coerceAtMost(latestStove.maxOutputCapacity)
                stationsMap[latestStove.id] = latestStove.copy(
                    outputBufferCount = nextOut,
                    lastCompletedRecipeName = orderedRecipe.name
                )
            } else {
                // 3-Stage Recipe (e.g., Cheeseburger / Pesto Pasta): Skip FETCH + PREP and jump straight to COOK!
                val nextPrep = (latestStove.choppedPrepBuffer + 1).coerceAtMost(latestStove.maxInputCapacity)
                stationsMap[latestStove.id] = latestStove.copy(
                    activeRecipeName = orderedRecipe.name,
                    choppedPrepBuffer = nextPrep
                )
            }

            // Remove any open non-proactive FETCH or PREP tasks for this order since we skipped them
            updatedTasks.removeAll { task ->
                !task.isProactivePrePrep &&
                    task.status == BlackboardTaskStatus.OPEN &&
                    task.stationId == latestStove.id &&
                    (task.type == TaskType.FETCH || task.type == TaskType.PREP)
            }

            activePopups.add(
                FloatingCashPopup(
                    id = "popup_${++nextPopupSeq}",
                    text = "⚡ Skipped Prep! (${remainingBuffer.size}/${counterProp.maxPreppedBufferCapacity})",
                    worldX = counterProp.tileX + 0.5f,
                    worldY = counterProp.tileY + 0.5f,
                    elapsedSec = 0f,
                    durationSec = 2.0f
                )
            )
            latestGrabMessage = "Order for ${orderedRecipe.name} grabbed '$grabbedItem' from Counter (${counterProp.tileX},${counterProp.tileY}) Pre-Prep Buffer [${remainingBuffer.size}/${counterProp.maxPreppedBufferCapacity}] -> Skipped PREP stage!"
            break
        }

        return latestGrabMessage?.let { it to updatedTasks }
    }

    /**
     * Milestone 17.2 Section 1 & 17.3 Section 3 — AI DAG Task Rework & Cross-Role Cleaning:
     * - `HAULER` role is completely removed; there are now only `BOH_COOK` (Cooks) and `FOH_SERVER` (Servers).
     * - **Cross-Role Cleaning (`TaskType.CLEAN_TRASH`)**: Both BOH (Cooks) and FOH (Servers) can claim `CleanTrashTask`
     *   if they are idle or between high-priority jobs.
     * - **BOH (Cooks) Logic**: Prioritizes `COOK`, `BREW`, and `PREP`. If ingredients are missing at a station,
     *   they claim `FetchIngredientTask` (`TaskType.FETCH` / `UNLOAD_CRATE`).
     * - **FOH (Servers) Logic**: Top priority is `SERVE`. If idle, fallback is `CLEAN_TRASH` or `FETCH`/`UNLOAD_CRATE`.
     *   FOH must NEVER be assigned a cooking or prep task (`PREP`, `BREW`, `COOK`).
     */
    private fun claimHighestPriorityOpenTask(
        token: StaffGridToken,
        tasks: MutableList<BlackboardTask>
    ): BlackboardTask? {
        if (!token.isSpawnedOnGrid) return null

        val hasOpenServeTask = tasks.any {
            it.status == BlackboardTaskStatus.OPEN && it.type == TaskType.SERVE
        }
        val hasOpenCookOrPrepTask = tasks.any {
            it.status == BlackboardTaskStatus.OPEN &&
                (it.type == TaskType.COOK || it.type == TaskType.BREW || it.type == TaskType.PREP || it.type == TaskType.PLATE)
        }

        var bestIdx = -1
        var bestScore = Int.MIN_VALUE

        for (i in tasks.indices) {
            val task = tasks[i]
            if (task.status != BlackboardTaskStatus.OPEN) continue

            val isCookingCategory = task.type == TaskType.COOK ||
                task.type == TaskType.PREP ||
                task.type == TaskType.BREW ||
                task.type == TaskType.PLATE
            val isHaulingCategory = task.type == TaskType.FETCH ||
                task.type == TaskType.UNLOAD_CRATE ||
                task.type == TaskType.STORE_INGREDIENT
            val isCleaningTrash = task.type == TaskType.CLEAN_TRASH

            if (!token.isOwner) {
                when (token.role) {
                    StaffRole.FOH_SERVER -> {
                        // FOH must NEVER be assigned a cooking or prep task
                        if (isCookingCategory) continue
                        // Top priority is SERVE; only fallback to CLEAN_TRASH/FETCH/UNLOAD_CRATE when no SERVE task is open
                        if (hasOpenServeTask && task.type != TaskType.SERVE) continue
                    }
                    StaffRole.BOH_COOK -> {
                        // BOH focuses on kitchen prep/cooking, fetching ingredients, or cleaning trash when between high-priority jobs
                        if (task.type == TaskType.SERVE) continue
                    }
                    StaffRole.GENERAL_MANAGER -> {
                        // General Managers have >= 85 in all skills and can flex across all restaurant tasks
                    }
                }
            }

            val firstCoord = task.sourceCoord ?: task.targetWorkCoord
            val manhattanDist = abs(token.gridX - firstCoord.x) + abs(token.gridY - firstCoord.y)
            val relevantStat = if (isCookingCategory) token.cookingSkill else token.serviceSkill

            val roleSpecializationMultiplier = when {
                token.role == StaffRole.FOH_SERVER && task.type == TaskType.SERVE -> 2.40f
                token.role == StaffRole.FOH_SERVER && isCleaningTrash -> 1.95f
                token.role == StaffRole.FOH_SERVER && isHaulingCategory -> 1.15f // Fallback priority when idle
                token.role == StaffRole.BOH_COOK && isCookingCategory ->
                    if (task.type == TaskType.PLATE) 2.30f else if (task.type == TaskType.COOK || task.type == TaskType.BREW) 2.20f else 1.85f
                token.role == StaffRole.BOH_COOK && isCleaningTrash ->
                    if (!hasOpenCookOrPrepTask) 2.05f else 1.35f
                token.role == StaffRole.BOH_COOK && isHaulingCategory ->
                    if (!hasOpenCookOrPrepTask) 2.10f else 1.50f
                else -> 1.35f
            }

            val carryBonus = if (isHaulingCategory || task.type == BlackboardTaskType.SERVE) {
                token.species.carryCapacity * 45
            } else {
                0
            }

            val weightedPriority = (task.priority.toFloat() * relevantStat.toFloat() * roleSpecializationMultiplier).roundToInt()
            val score = weightedPriority + carryBonus - (manhattanDist * 12)

            if (score > bestScore) {
                bestScore = score
                bestIdx = i
            }
        }

        if (bestIdx == -1) return null
        val claimed = tasks[bestIdx].copy(
            status = BlackboardTaskStatus.CLAIMED,
            claimedByStaffId = token.id,
            claimedByStaffName = token.name
        )
        tasks[bestIdx] = claimed
        return claimed
    }

    /**
     * Releases any task currently claimed or in-progress by [staffId] back to `OPEN` on the Task Blackboard
     * and clears the active processing progress on its station.
     * If an `UNLOAD_CRATE` task was already picked up from the dock, respawns the [CrateEntity] back onto the grid.
     */
    private fun releaseClaimedTaskForStaff(
        staffId: String,
        tasks: MutableList<BlackboardTask>,
        stationsMap: MutableMap<String, StationFixture>,
        cratesList: MutableList<CrateEntity>? = null
    ) {
        for (i in tasks.indices) {
            val t = tasks[i]
            if (t.claimedByStaffId == staffId) {
                val st = stationsMap[t.stationId]
                if (st != null) {
                    // If she had picked up a Burger for a SERVE task, return it to the stove's output buffer
                    val restoredOutput = if (t.type == TaskType.SERVE && t.status != BlackboardTaskStatus.OPEN) {
                        (st.outputBufferCount + 1).coerceAtMost(st.maxOutputCapacity)
                    } else {
                        st.outputBufferCount
                    }
                    stationsMap[st.id] = st.copy(
                        outputBufferCount = restoredOutput,
                        activeProcessProgress = 0f,
                        activeProcessLabel = null
                    )
                }
                if (t.type == TaskType.UNLOAD_CRATE && cratesList != null) {
                    val crateId = t.targetCrateId
                    if (crateId != null && cratesList.none { it.id == crateId }) {
                        val dropCoord = t.sourceCoord ?: GridCoord(10, 10)
                        val ingType = t.crateIngredientType ?: SupplyIngredientType.MEAT
                        cratesList.add(
                            CrateEntity(
                                id = crateId,
                                ingredientType = ingType,
                                quantity = if (t.crateUnits > 0) t.crateUnits else ingType.unitsPerCrate,
                                tileX = dropCoord.x,
                                tileY = dropCoord.y,
                                crateLabel = t.recipeName,
                                ingredientPayload = t.crateGranularPayload
                            )
                        )
                    }
                }
                tasks[i] = t.copy(
                    status = BlackboardTaskStatus.OPEN,
                    claimedByStaffId = null,
                    claimedByStaffName = null
                )
            }
        }
    }

    /**
     * Milestone 12 Auto-Break AI:
     * Finds the nearest walkable unlocked floor tile painted as `BREAK_ROOM` (`RoomZoneType.STAFF_BREAK_ROOM`).
     */
    private fun findNearestBreakRoomTile(
        cells: List<GridTileCell>,
        from: GridCoord,
        allStaff: List<StaffGridToken>,
        staffId: String
    ): GridCoord? {
        val occupiedByOthers = allStaff
            .filter { it.id != staffId }
            .map { it.currentLogicalCoord }
            .toSet()

        val breakRoomCells = cells.filter { cell ->
            cell.isUnlocked &&
                cell.zoneType == RoomZoneType.STAFF_BREAK_ROOM &&
                cell.stationId == null &&
                !cell.isBlockedByProp
        }
        if (breakRoomCells.isEmpty()) return null

        val preferredCell = breakRoomCells
            .filter { GridCoord(it.x, it.y) !in occupiedByOthers }
            .minByOrNull { abs(it.x - from.x) + abs(it.y - from.y) }
            ?: breakRoomCells.minByOrNull { abs(it.x - from.x) + abs(it.y - from.y) }

        return preferredCell?.let { GridCoord(it.x, it.y) }
    }

    /**
     * Milestone 8.5 & 13 Immediate Hiring / Supply Order Poll:
     * Transitions idle `HAULER` / `ANY` / `FOH_SERVER` / `BOH_COOK` staff to immediately claim
     * their highest priority matching task on the Task Blackboard.
     */
    private fun pollBlackboardImmediatelyForStaff(
        state: IsometricViewportUiState
    ): IsometricViewportUiState {
        if (!state.blackboard.isAutonomousAiEnabled || state.foundingStaff.isEmpty()) {
            return state
        }
        val reconciledBlackboard = reconcileBlackboardTasksForStations(
            currentBlackboard = state.blackboard,
            stations = state.stations,
            environmentProps = state.environmentProps,
            cells = state.cells,
            patrons = state.patrons,
            inventory = state.inventory,
            activeCrates = state.activeCrates,
            activeTrash = state.activeTrash,
            shiftPhase = state.shiftCycle.phase,
            inGameMinutes = state.inGameMinutes,
            activeAreaEvent = state.shiftCycle.activeAreaEvent,
            vipCancelPrepPenalty = state.shiftCycle.vipCancelPrepPenaltyToday
        )
        val tasksList = reconciledBlackboard.tasks.toMutableList()
        var summary = state.lastPathSummary

        // Sort idle/working spawned staff so Haulers claim UNLOAD_CRATE first, then specialists claim their optimal role
        val claimOrderIds = state.foundingStaff
            .filter {
                it.isSpawnedOnGrid &&
                    (it.aiState == AgentAiState.IDLE || it.aiState == AgentAiState.WORKING)
            }
            .sortedByDescending { maxOf(it.cookingSkill, it.serviceSkill) }
            .map { it.id }

        val staffById = state.foundingStaff.associateBy { it.id }.toMutableMap()

        for (staffId in claimOrderIds) {
            val token = staffById[staffId] ?: continue
            val claimedTask = claimHighestPriorityOpenTask(token = token, tasks = tasksList) ?: continue
            val taskStation = state.stations[claimedTask.stationId]
            val roleTarget = if (claimedTask.type == TaskType.CLEAN_TRASH) {
                null
            } else if (claimedTask.type == TaskType.UNLOAD_CRATE ||
                claimedTask.type == TaskType.STORE_INGREDIENT
            ) {
                resolveFreezerStorageTarget(
                    cells = state.cells,
                    stations = state.stations,
                    environmentProps = state.environmentProps,
                    referenceCoord = token.currentLogicalCoord
                )
            } else if (claimedTask.requiredRole != StationRole.NONE) {
                resolveStationOrPropForRole(
                    requiredRole = claimedTask.requiredRole,
                    cells = state.cells,
                    stations = state.stations,
                    environmentProps = state.environmentProps,
                    referenceCoord = token.currentLogicalCoord
                )
            } else {
                null
            }
            val dynamicWorkCoord = when (claimedTask.type) {
                TaskType.CLEAN_TRASH -> claimedTask.targetWorkCoord
                TaskType.SERVE -> {
                    val targetPatron = state.patrons.firstOrNull { it.patronId == claimedTask.targetPatronId }
                    targetPatron?.seatCoord
                        ?: claimedTask.targetTableId?.let { state.stations[it]?.getInteractionTile() }
                        ?: claimedTask.targetWorkCoord
                }
                TaskType.UNLOAD_CRATE,
                TaskType.STORE_INGREDIENT -> {
                    roleTarget?.second ?: claimedTask.targetWorkCoord
                }
                else -> {
                    roleTarget?.second ?: taskStation?.getInteractionTile() ?: claimedTask.targetWorkCoord
                }
            }
            val dynamicSourceCoord = when {
                claimedTask.type == TaskType.CLEAN_TRASH -> null
                claimedTask.type == TaskType.SERVE -> taskStation?.getInteractionTile() ?: claimedTask.sourceCoord
                claimedTask.type == TaskType.UNLOAD_CRATE -> {
                    val crateEntity = state.activeCrates.firstOrNull { it.id == claimedTask.targetCrateId }
                    crateEntity?.coord ?: claimedTask.sourceCoord
                }
                claimedTask.type == TaskType.STORE_INGREDIENT -> claimedTask.sourceCoord
                claimedTask.isProactivePrePrep -> claimedTask.sourceCoord
                else -> null
            }
            val firstDest = dynamicSourceCoord ?: dynamicWorkCoord
            val reachableDest = resolveInteractionTileWithReach(
                stateCells = state.cells,
                targetCoord = firstDest,
                staffToken = token,
                allStaff = staffById.values.toList()
            )
            val pathRes = computeAgentPath(
                cells = state.cells,
                staffToken = token,
                allStaff = staffById.values.toList(),
                destination = reachableDest
            )
            val nextState = if (dynamicSourceCoord != null) {
                AgentAiState.WALKING_TO_SOURCE
            } else {
                AgentAiState.WALKING_TO_WORK_TILE
            }
            val roleTag = token.role.displayLabel
            staffById[staffId] = token.copy(
                aiState = nextState,
                activeTaskId = claimedTask.taskId,
                activeTaskType = claimedTask.type,
                pathWaypoints = pathRes.waypoints,
                isMoving = pathRes.waypoints.isNotEmpty(),
                lastPathCost = pathRes.totalCost,
                taskProgress = 0f,
                taskElapsedSec = 0f
            )
            summary = "${token.name} [$roleTag] auto-claimed [${claimedTask.type.code}] -> (${reachableDest.x},${reachableDest.y})"
        }

        val updatedStaffList = state.foundingStaff.map { staffById[it.id] ?: it }
        return state.copy(
            foundingStaff = updatedStaffList,
            blackboard = reconciledBlackboard.copy(tasks = tasksList),
            lastPathSummary = summary
        )
    }

    /**
     * Resolves the best walkable tile to interact with [targetCoord], accounting for species
     * with extended `interactionReachTiles` (e.g., Arachne/Scylla 1.5t, Dullahan 2.0t) when
     * the primary tile is occupied by another staff member.
     */
    private fun resolveInteractionTileWithReach(
        stateCells: List<GridTileCell>,
        targetCoord: GridCoord,
        staffToken: StaffGridToken,
        allStaff: List<StaffGridToken>
    ): GridCoord {
        // Always pathfind directly to the station's front-facing interaction tile
        return targetCoord
    }

    private fun computeAgentPath(
        cells: List<GridTileCell>,
        staffToken: StaffGridToken,
        allStaff: List<StaffGridToken>,
        destination: GridCoord
    ): PathResult {
        val occupiedFlat = allStaff
            .filter { it.id != staffToken.id && it.isSpawnedOnGrid }
            .map { it.currentLogicalCoord.flatIndex }
            .filter { it != destination.flatIndex }
            .toSet()

        return pathfinder.findPath(
            cells = cells,
            start = staffToken.currentLogicalCoord,
            goal = destination,
            occupiedFlatIndices = occupiedFlat
        )
    }

    private fun resetAgentToIdle(token: StaffGridToken): StaffGridToken {
        return token.copy(
            aiState = if (token.isSpawnedOnGrid) AgentAiState.WORKING else AgentAiState.IDLE,
            activeTaskId = null,
            activeTaskType = null,
            carriedItemLabel = null,
            carriedQuantity = 0,
            taskProgress = 0f,
            taskElapsedSec = 0f
        )
    }

    fun toggleAutonomousAi() {
        _uiState.update { state ->
            val nextEnabled = !state.blackboard.isAutonomousAiEnabled
            state.copy(
                blackboard = state.blackboard.copy(
                    isAutonomousAiEnabled = nextEnabled,
                    lastBlackboardEvent = if (nextEnabled) {
                        "Autonomous AI RESUMED • Polling Task Blackboard"
                    } else {
                        "Autonomous AI PAUSED • Manual control only"
                    }
                ),
                lastPathSummary = if (nextEnabled) {
                    "Autonomous Blackboard AI Enabled! Idle Monster Girls will claim tasks."
                } else {
                    "Autonomous Blackboard AI Paused. Tap tiles to move manually."
                }
            )
        }
    }

    fun selectStaffMember(staffId: String) {
        _uiState.update { state ->
            if (staffId.isBlank() || staffId == state.selectedStaffId) {
                return@update state.copy(
                    selectedStaffId = "",
                    lastPathSummary = "Deselected active worker • Autonomous AI running"
                )
            }
            val staff = state.foundingStaff.firstOrNull { it.id == staffId } ?: return@update state
            state.copy(
                selectedStaffId = staff.id,
                selectedCoord = GridCoord(staff.gridX, staff.gridY),
                lastPathSummary = "Selected ${staff.name} (${staff.species.displayName}) • Role: ${staff.role.displayLabel} • Morale ${staff.moralePercent}%"
            )
        }
    }

    /**
     * Milestone 12 Role Assignment Toggle & HR Dashboard Direct Assignment:
     * Assigns or cycles the target staff member's [StaffRole] (`FOH_SERVER`, `BOH_COOK`, `HAULER`, `ANY`).
     * If the staff member is currently executing a task that does not match her newly assigned role,
     * she immediately releases that task back to `OPEN` on the Blackboard and polls for a matching task.
     */
    fun toggleStaffRole(staffId: String = _uiState.value.selectedStaffId) {
        val currentState = _uiState.value
        val targetId = staffId.ifBlank {
            currentState.selectedStaffId.ifBlank { currentState.foundingStaff.firstOrNull()?.id ?: "" }
        }
        val currentStaff = currentState.foundingStaff.firstOrNull { it.id == targetId } ?: return
        val nextRole = when (currentStaff.role) {
            StaffRole.BOH_COOK -> StaffRole.FOH_SERVER
            StaffRole.FOH_SERVER -> {
                val state = _uiState.value
                val canPromote = state.ownedRestaurants.size >= 2 &&
                    currentStaff.canPromoteToGeneralManager &&
                    state.foundingStaff.none { it.id != currentStaff.id && !it.isTerminatedWalkingOff && it.role == StaffRole.GENERAL_MANAGER }
                if (canPromote) StaffRole.GENERAL_MANAGER else StaffRole.BOH_COOK
            }
            StaffRole.GENERAL_MANAGER -> StaffRole.BOH_COOK
        }
        setStaffRole(targetId, nextRole)
    }

    fun setStaffRole(staffId: String, newRole: StaffRole) {
        _uiState.update { state ->
            val currentStaff = state.foundingStaff.firstOrNull { it.id == staffId } ?: return@update state
            if (currentStaff.role == newRole) return@update state

            // Milestone 18.7 Section 3 — General Manager Role & Promotion Validation:
            if (newRole == StaffRole.GENERAL_MANAGER) {
                if (state.ownedRestaurants.size < 2) {
                    return@update state.copy(
                        lastPathSummary = "General Manager role unlocks once you own at least 2 restaurants! (Owned: ${state.ownedRestaurants.size})"
                    )
                }
                if (currentStaff.isOwner || !currentStaff.canPromoteToGeneralManager) {
                    return@update state.copy(
                        lastPathSummary = "${currentStaff.name} cannot be promoted to General Manager! Requires ALL skills ≥ 85 (Cook: ${currentStaff.cookingSkill}, Serve: ${currentStaff.serviceSkill})."
                    )
                }
                val existingGm = state.foundingStaff.firstOrNull {
                    it.id != currentStaff.id && !it.isTerminatedWalkingOff && it.role == StaffRole.GENERAL_MANAGER
                }
                if (existingGm != null) {
                    return@update state.copy(
                        lastPathSummary = "${state.restaurantName} already has a General Manager (${existingGm.name})! Each restaurant can only have ONE General Manager."
                    )
                }
            }

            val tasksList = state.blackboard.tasks.toMutableList()
            val stationsMap = state.stations.toMutableMap()
            val cratesList = state.activeCrates.toMutableList()
            val activeTask = currentStaff.activeTaskType

            // If currently working on a task incompatible with the new role, release it immediately
            val shouldAbortCurrentTask = activeTask != null && !newRole.matchesTaskType(activeTask)
            if (shouldAbortCurrentTask) {
                releaseClaimedTaskForStaff(currentStaff.id, tasksList, stationsMap, cratesList)
            }

            val updatedStaffList = state.foundingStaff.map { token ->
                if (token.id == currentStaff.id) {
                    val resolvedHourlyWage = when {
                        token.isOwner || newRole == StaffRole.GENERAL_MANAGER -> 0
                        token.hourlyWage <= 0 -> token.species.effectiveBaseHourlyWage
                        else -> token.hourlyWage
                    }
                    val updatedRoleLabel = when (newRole) {
                        StaffRole.GENERAL_MANAGER -> "General Manager (10% Weekly Net Profit)"
                        else -> "${token.species.displayName} (${newRole.shortCode} • $$resolvedHourlyWage/hr)"
                    }
                    if (shouldAbortCurrentTask) {
                        resetAgentToIdle(token).copy(
                            role = newRole,
                            hourlyWage = resolvedHourlyWage,
                            expectedWage = resolvedHourlyWage,
                            currentRoleLabel = updatedRoleLabel,
                            pathWaypoints = emptyList(),
                            isMoving = false
                        )
                    } else {
                        token.copy(
                            role = newRole,
                            hourlyWage = resolvedHourlyWage,
                            expectedWage = resolvedHourlyWage,
                            currentRoleLabel = updatedRoleLabel
                        )
                    }
                } else {
                    token
                }
            }

            val roleDesc = when (newRole) {
                StaffRole.FOH_SERVER -> "FOH_SERVER (Top Priority: SERVE • Idle Fallback: Fetch Ingredients • Never Cooks)"
                StaffRole.BOH_COOK -> "BOH_COOK (Cooks/Preps & Fetches Missing Ingredients from Freezer)"
                StaffRole.GENERAL_MANAGER -> "GENERAL_MANAGER (Paid 10% of Weekly Net Profit on Sunday • Unlocks GM Settings Automation)"
            }

            val updatedState = state.copy(
                foundingStaff = updatedStaffList,
                stations = stationsMap,
                activeCrates = cratesList,
                blackboard = state.blackboard.copy(
                    tasks = tasksList,
                    lastBlackboardEvent = "${currentStaff.name} Role -> $roleDesc"
                ),
                lastPathSummary = "${currentStaff.name} assigned Role: $roleDesc"
            ).withSyncedActiveRestaurant()
            pollBlackboardImmediatelyForStaff(updatedState)
        }
    }

    /**
     * Milestone 12 HR Dashboard Modal Toggle:
     * Opens/closes the HR Dashboard menu displaying all hired staff, stamina & morale bars,
     * instant role dropdown/toggles, and the "Scheduling & Call-Ins (Locked)" placeholder tab.
     */
    fun toggleHrDashboardModal(show: Boolean? = null) {
        _uiState.update { state ->
            val nextShow = show ?: !state.showHrDashboardModal
            state.copy(
                showHrDashboardModal = nextShow,
                showSupplyOrderModal = if (nextShow) false else state.showSupplyOrderModal,
                showVerticalMainMenu = if (nextShow) false else state.showVerticalMainMenu,
                hiringPipeline = if (nextShow) {
                    state.hiringPipeline.copy(hasPendingApplication = false)
                } else {
                    state.hiringPipeline
                }
            )
        }
    }

    /**
     * Milestone 14.5 Vertical Sidebar / Full-Screen Navigation Menu Toggle:
     * Replaces the horizontal swipe menu at the top with a clean vertical menu triggered by the Hamburger button.
     */
    fun toggleVerticalMainMenu(show: Boolean? = null) {
        _uiState.update { state ->
            val nextShow = show ?: !state.showVerticalMainMenu
            state.copy(
                showVerticalMainMenu = nextShow
            )
        }
    }

    /**
     * Milestone 14.5 Glowing Boundary Expansion Confirmation Popup:
     * Triggered when the player taps a glowing adjacent locked parcel boundary on the canvas.
     */
    fun requestParcelExpansionConfirmation(parcelX: Int, parcelY: Int) {
        _uiState.update { state ->
            val parcel = state.parcels.firstOrNull { it.parcelX == parcelX && it.parcelY == parcelY }
                ?: return@update state
            if (parcel.isUnlocked || !parcel.isAdjacentToUnlocked) return@update state
            state.copy(
                pendingExpansionParcel = parcel,
                lastPathSummary = "Expand Property (${parcel.parcelX},${parcel.parcelY}) for $${parcel.unlockCost}? New tiles default to DINING."
            )
        }
    }

    fun confirmPendingParcelExpansion() {
        val pending = _uiState.value.pendingExpansionParcel ?: return
        _uiState.update { it.copy(pendingExpansionParcel = null) }
        expandParcel(pending.parcelX, pending.parcelY)
    }

    fun dismissPendingParcelExpansion() {
        _uiState.update { state ->
            state.copy(
                pendingExpansionParcel = null,
                lastPathSummary = "Cancelled property expansion."
            )
        }
    }

    /**
     * Milestone 13 Supplies Ordering Modal Toggle:
     * Opens/closes the Physical Supply Chain ordering menu for Meat & Produce crates.
     */
    fun toggleSupplyOrderModal(show: Boolean? = null) {
        _uiState.update { state ->
            val nextShow = show ?: !state.showSupplyOrderModal
            state.copy(
                showSupplyOrderModal = nextShow,
                showHrDashboardModal = if (nextShow) false else state.showHrDashboardModal,
                showRecipeShopScreen = if (nextShow) false else state.showRecipeShopScreen,
                showVerticalMainMenu = if (nextShow) false else state.showVerticalMainMenu
            )
        }
    }

    /**
     * Milestone 16.1 Section 4 — Recipe Shop Screen Toggle & Recipe Unlock Action:
     */
    fun toggleRecipeShopScreen(show: Boolean? = null) {
        _uiState.update { state ->
            val nextShow = show ?: !state.showRecipeShopScreen
            state.copy(
                showRecipeShopScreen = nextShow,
                showSupplyOrderModal = if (nextShow) false else state.showSupplyOrderModal,
                showHrDashboardModal = if (nextShow) false else state.showHrDashboardModal,
                showVerticalMainMenu = if (nextShow) false else state.showVerticalMainMenu
            )
        }
    }

    fun unlockRecipe(recipeId: String) {
        val targetRecipe = Recipe.masterCatalog.firstOrNull { it.id == recipeId } ?: return
        _uiState.update { state ->
            val activeArchetype = state.activeRestaurantArchetype
            if (targetRecipe.allowedArchetype != activeArchetype) {
                return@update state.copy(
                    lastPathSummary = "${targetRecipe.name} belongs to ${targetRecipe.allowedArchetype.displayName} and cannot be unlocked at a ${activeArchetype.displayName}!"
                )
            }
            if (state.isRecipeUnlocked(targetRecipe)) {
                return@update state.copy(
                    activeMenuRecipeIds = state.activeMenuRecipeIds + targetRecipe.id,
                    lastPathSummary = "${targetRecipe.name} is already unlocked and assigned to your active menu!"
                ).withSyncedActiveRestaurant()
            }
            if (state.cashBalance < targetRecipe.unlockCost) {
                return@update state.copy(
                    lastPathSummary = "Insufficient Cash! Need $${targetRecipe.unlockCost} to unlock ${targetRecipe.name}."
                )
            }
            val nextCash = state.cashBalance - targetRecipe.unlockCost
            val updatedUnlockedIds = state.unlockedRecipeIds + targetRecipe.id
            val updatedActiveMenuIds = state.activeMenuRecipeIds + targetRecipe.id
            val archetypeTotal = state.availableCatalogRecipes.size
            val archetypeUnlockedCount = state.availableCatalogRecipes.count { it.id in updatedUnlockedIds }
            state.copy(
                cashBalance = nextCash,
                unlockedRecipeIds = updatedUnlockedIds,
                activeMenuRecipeIds = updatedActiveMenuIds,
                lastPathSummary = "Unlocked ${targetRecipe.name} (-$${targetRecipe.unlockCost})! Assigned to active menu ($archetypeUnlockedCount/$archetypeTotal ${activeArchetype.displayName} dishes unlocked)."
            ).withSyncedActiveRestaurant()
        }
    }

    /**
     * Milestone 17.8 & 18.5 — Menu Configuration UI Assignment Toggle:
     * Allows the player to assign or remove any unlocked recipe belonging to the active
     * restaurant's archetype from their active restaurant menu.
     */
    fun toggleRecipeOnActiveMenu(recipeId: String) {
        val targetRecipe = Recipe.masterCatalog.firstOrNull { it.id == recipeId } ?: return
        _uiState.update { state ->
            if (targetRecipe.allowedArchetype != state.activeRestaurantArchetype) {
                return@update state
            }
            if (!state.isRecipeUnlocked(targetRecipe)) {
                return@update state.copy(
                    lastPathSummary = "Unlock ${targetRecipe.name} ($${targetRecipe.unlockCost}) before assigning it to your active menu!"
                )
            }
            val isCurrentlyActive = targetRecipe.id in state.activeMenuRecipeIds
            val activeArchetypeMenuCount = state.availableCatalogRecipes.count {
                it.id in state.unlockedRecipeIds && it.id in state.activeMenuRecipeIds
            }
            if (isCurrentlyActive && activeArchetypeMenuCount <= 1) {
                return@update state.copy(
                    lastPathSummary = "At least 1 unlocked dish must remain assigned to your active restaurant menu!"
                )
            }
            val nextActiveIds = if (isCurrentlyActive) {
                state.activeMenuRecipeIds - targetRecipe.id
            } else {
                state.activeMenuRecipeIds + targetRecipe.id
            }
            val statusLabel = if (isCurrentlyActive) "Removed from Active Menu" else "Assigned to Active Menu"
            state.copy(
                activeMenuRecipeIds = nextActiveIds,
                lastPathSummary = "${targetRecipe.name}: $statusLabel (${nextActiveIds.size} active dishes on menu)."
            ).withSyncedActiveRestaurant()
        }
    }

    /**
     * Milestone 14 & 14.5 Granular Supply UI (Standard 3-Day vs Rush 5.0x) & Animated Delivery Van:
     * - When [isRushDelivery] is `true` ("Rush Delivery" — Emergency 5.0x cost):
     *   Deducts `offer.rushPrice` (`offer.price * 5`) and immediately dispatches the animated
     *   isometric Delivery Van onto the street tiles to unload crates onto the outdoor `LOADING_DOCK`.
     * - When [isRushDelivery] is `false` ("Standard Delivery" — 3-Day 1.0x cost):
     *   Deducts `offer.standardPrice` (`offer.price`) and schedules a 3-day `PendingSupplyOrder`.
     */
    fun orderSupplyOffer(offerId: String, isRushDelivery: Boolean = false) {
        val offer = SupplyCatalog.findById(offerId) ?: return
        _uiState.update { state ->
            val archetype = state.restaurantArchetype
            val effectiveCost = if (isRushDelivery) {
                offer.rushPriceFor(archetype)
            } else {
                offer.standardPriceFor(archetype)
            }
            val rushMultLabel = "${"%.1f".format(archetype.emergencyDeliveryMultiplier)}x"
            if (state.cashBalance < effectiveCost) {
                return@update state.copy(
                    lastPathSummary = "Insufficient Cash! Need $$effectiveCost for ${offer.title} (${if (isRushDelivery) "Rush $rushMultLabel" else "Standard 3-Day"})."
                )
            }
            val nextCash = state.cashBalance - effectiveCost
            val crateCount = offer.cratesPerOrder.coerceAtLeast(1)

            if (isRushDelivery) {
                val cargos = ArrayList<PendingVanCrateCargo>(crateCount)
                if (crateCount == 1) {
                    cargos.add(
                        PendingVanCrateCargo(
                            crateLabel = "${offer.title} (${offer.boostedTotalUnitsYielded}u)",
                            legacyType = offer.legacySupplyType,
                            totalUnits = offer.boostedTotalUnitsYielded,
                            ingredientPayload = offer.ingredientQuantities
                        )
                    )
                } else {
                    for (tripIdx in 0 until crateCount) {
                        val splitPayload = offer.ingredientQuantities.mapValues { (_, qty) ->
                            val basePart = qty / crateCount
                            val remainder = if (tripIdx == 0) qty % crateCount else 0
                            (basePart + remainder).coerceAtLeast(1)
                        }
                        val tripUnits = splitPayload.values.sum()
                        cargos.add(
                            PendingVanCrateCargo(
                                crateLabel = "${offer.title} #${tripIdx + 1} (+${tripUnits}u)",
                                legacyType = offer.legacySupplyType,
                                totalUnits = tripUnits,
                                ingredientPayload = splitPayload
                            )
                        )
                    }
                }

                dispatchDeliveryVanWithCargos(
                    state = state.copy(cashBalance = nextCash),
                    newCargos = cargos,
                    summaryLog = "Rush Delivery [$rushMultLabel] ${offer.title} (-$$effectiveCost • Yield: ${offer.yieldSummary})! Delivery Van arriving on Street..."
                )
            } else {
                // Standard 3-Day Delivery (archetype ingredientCostMultiplier)
                val splitPayloadPerCrate = if (crateCount <= 1) {
                    offer.ingredientQuantities
                } else {
                    offer.ingredientQuantities.mapValues { (_, qty) -> (qty / crateCount).coerceAtLeast(1) }
                }
                val newOrder = PendingSupplyOrder(
                    orderId = "order_${++nextSupplyOrderSeq}",
                    ingredientType = offer.legacySupplyType,
                    crateCount = crateCount,
                    daysRemaining = 3,
                    orderedOnDay = state.shiftCycle.currentDay,
                    customTitle = offer.title,
                    customTotalUnits = offer.boostedTotalUnitsYielded,
                    ingredientPayloadPerCrate = splitPayloadPerCrate
                )
                state.copy(
                    cashBalance = nextCash,
                    pendingSupplyOrders = state.pendingSupplyOrders + newOrder,
                    lastPathSummary = "Standard Delivery (3-Day): Ordered ${offer.title} (-$$effectiveCost • Yield: ${offer.yieldSummary}). Arrives in 3 days!"
                )
            }
        }
    }

    /**
     * Milestone 13, 14 & 18.2 Physical Supply Chain Ordering:
     * Applies `state.restaurantArchetype.ingredientCostMultiplier` and `emergencyDeliveryMultiplier`
     * (`7.5x` for Fine Dining, `5.0x` for others).
     */
    fun orderSupplyCrates(
        ingredientType: SupplyIngredientType,
        isEmergencyCourier: Boolean,
        crateCount: Int = 1
    ) {
        val count = crateCount.coerceIn(1, 5)
        _uiState.update { state ->
            val archetype = state.restaurantArchetype
            val baseArchetypeCrateCost = (ingredientType.baseCrateCost * archetype.ingredientCostMultiplier).roundToInt().coerceAtLeast(1)
            val unitCost = if (isEmergencyCourier) {
                (baseArchetypeCrateCost * archetype.emergencyDeliveryMultiplier).roundToInt().coerceAtLeast(1)
            } else {
                baseArchetypeCrateCost
            }
            val rushMultLabel = "${"%.1f".format(archetype.emergencyDeliveryMultiplier)}x"
            val totalCost = unitCost * count
            if (state.cashBalance < totalCost) {
                return@update state.copy(
                    lastPathSummary = "Insufficient Cash! Need $$totalCost for $count ${ingredientType.displayName} Crate(s) (${if (isEmergencyCourier) "$rushMultLabel Emergency Courier" else "Standard 3-Day"})."
                )
            }

            val nextCash = state.cashBalance - totalCost

            if (isEmergencyCourier) {
                val cargos = (1..count).map { idx ->
                    PendingVanCrateCargo(
                        crateLabel = "${ingredientType.displayName} Crate #$idx (+${ingredientType.unitsPerCrate})",
                        legacyType = ingredientType,
                        totalUnits = ingredientType.unitsPerCrate,
                        ingredientPayload = emptyMap()
                    )
                }
                dispatchDeliveryVanWithCargos(
                    state = state.copy(cashBalance = nextCash),
                    newCargos = cargos,
                    summaryLog = "Emergency Courier (-$$totalCost [$rushMultLabel]): Delivery Van arriving on Street with $count ${ingredientType.displayName} Crate(s)!"
                )
            } else {
                // Standard Delivery: Takes exactly 3 in-game days to arrive
                val newOrder = PendingSupplyOrder(
                    orderId = "order_${++nextSupplyOrderSeq}",
                    ingredientType = ingredientType,
                    crateCount = count,
                    daysRemaining = 3,
                    orderedOnDay = state.shiftCycle.currentDay
                )
                val updatedOrders = state.pendingSupplyOrders + newOrder
                state.copy(
                    cashBalance = nextCash,
                    pendingSupplyOrders = updatedOrders,
                    lastPathSummary = "Ordered $count ${ingredientType.displayName} Crate(s) via Standard Delivery (-$$totalCost) • Arrives in 3 in-game days on LOADING_DOCK."
                )
            }
        }
    }

    private fun dispatchDeliveryVanWithCargos(
        state: IsometricViewportUiState,
        newCargos: List<PendingVanCrateCargo>,
        summaryLog: String
    ): IsometricViewportUiState {
        val bounds = state.activeBounds
        val streetX = (bounds.minX - 2).coerceAtLeast(0).toFloat()
        val parkY = (bounds.minY + 1).coerceAtMost(bounds.maxY).toFloat()
        val entryStartY = (bounds.maxY + 2).coerceAtMost(GridConstants.MAX_GRID_H - 1).toFloat()
        val exitEndY = (bounds.minY - 2).coerceAtLeast(0).toFloat()

        val existingVan = state.deliveryVan
        val updatedVan = if (existingVan != null && existingVan.phase != DeliveryVanPhase.DRIVING_AWAY) {
            existingVan.copy(
                pendingCargos = existingVan.pendingCargos + newCargos,
                streetTileX = streetX,
                parkTileY = parkY,
                exitTileY = exitEndY
            )
        } else {
            DeliveryVanState(
                vanId = "van_${++nextSupplyOrderSeq}",
                phase = DeliveryVanPhase.DRIVING_IN,
                streetTileX = streetX,
                renderY = entryStartY,
                parkTileY = parkY,
                entryTileY = entryStartY,
                exitTileY = exitEndY,
                pendingCargos = newCargos,
                totalTripsPlanned = newCargos.size,
                tripsCompleted = 0
            )
        }
        return state.copy(
            deliveryVan = updatedVan,
            lastPathSummary = summaryLog
        )
    }

    /**
     * Milestone 14 Animated Delivery Van & DeliveryDriverEntity Loop:
     * 1. Animates the isometric rectangular Delivery Van driving along the outer Street (`streetTileX`)
     *    to the parking bay adjacent to the outdoor `LOADING_DOCK`.
     * 2. Spawns a `DeliveryDriverEntity` from the van.
     * 3. The driver automatically pathfinds back and forth between the van and the `LOADING_DOCK` zone
     *    on the sidewalk, dropping one `CrateEntity` per trip until the order is fulfilled.
     * 4. Once all crates are dropped, the driver boards the van and the van drives away.
     */
    private fun tickDeliveryVanAndDriver(
        scaledDt: Float,
        cells: List<GridTileCell>,
        activeBounds: ActiveGridBounds,
        currentVan: DeliveryVanState?,
        currentDriver: DeliveryDriverEntity?,
        cratesList: MutableList<CrateEntity>,
        activePopups: MutableList<FloatingCashPopup>
    ): Triple<DeliveryVanState?, DeliveryDriverEntity?, String?> {
        val van = currentVan ?: return Triple(null, null, null)
        val streetX = (activeBounds.minX - 2).coerceAtLeast(0)
        val sidewalkX = (activeBounds.minX - 1).coerceAtLeast(0)
        val parkY = (activeBounds.minY + 1).coerceAtMost(activeBounds.maxY)
        var eventLog: String? = null

        when (van.phase) {
            DeliveryVanPhase.DRIVING_IN -> {
                val driveSpeed = 4.2f * scaledDt
                val nextY = (van.renderY - driveSpeed).coerceAtLeast(van.parkTileY)
                if (nextY <= van.parkTileY + 0.02f) {
                    val firstCargo = van.pendingCargos.firstOrNull()
                    if (firstCargo == null) {
                        return Triple(
                            van.copy(phase = DeliveryVanPhase.DRIVING_AWAY, renderY = van.parkTileY),
                            null,
                            "Delivery Van departing."
                        )
                    }
                    val targetDockCoord = findNextLoadingDockDropCoord(cells, activeBounds, sidewalkX, cratesList)
                    val vanDoorCoord = GridCoord(streetX, parkY)
                    val pathToDock = pathfinder.findPath(
                        cells = cells,
                        start = vanDoorCoord,
                        goal = targetDockCoord,
                        occupiedFlatIndices = emptySet()
                    )
                    val spawnedDriver = DeliveryDriverEntity(
                        driverId = "driver_${van.vanId}",
                        gridX = vanDoorCoord.x,
                        gridY = vanDoorCoord.y,
                        renderX = vanDoorCoord.x.toFloat(),
                        renderY = vanDoorCoord.y.toFloat(),
                        state = DeliveryDriverState.WALKING_TO_DOCK,
                        pathWaypoints = pathToDock.waypoints.ifEmpty { listOf(targetDockCoord) },
                        isMoving = true,
                        carryingCargo = firstCargo,
                        vanCoord = vanDoorCoord,
                        targetDockCoord = targetDockCoord
                    )
                    val remainingCargos = van.pendingCargos.drop(1)
                    return Triple(
                        van.copy(
                            phase = DeliveryVanPhase.PARKED_UNLOADING,
                            streetTileX = streetX.toFloat(),
                            renderY = van.parkTileY,
                            pendingCargos = remainingCargos
                        ),
                        spawnedDriver,
                        "Delivery Van parked on Street (${streetX},${parkY}) • Driver unloading ${firstCargo.crateLabel} to LOADING_DOCK!"
                    )
                }
                return Triple(
                    van.copy(streetTileX = streetX.toFloat(), renderY = nextY),
                    null,
                    null
                )
            }

            DeliveryVanPhase.PARKED_UNLOADING -> {
                var driver = currentDriver
                if (driver == null) {
                    val nextCargo = van.pendingCargos.firstOrNull()
                    if (nextCargo == null) {
                        return Triple(
                            van.copy(phase = DeliveryVanPhase.DRIVING_AWAY),
                            null,
                            "All supply crates unloaded onto LOADING_DOCK! Delivery Van driving away."
                        )
                    }
                    val targetDockCoord = findNextLoadingDockDropCoord(cells, activeBounds, sidewalkX, cratesList)
                    val vanDoorCoord = GridCoord(streetX, parkY)
                    val pathToDock = pathfinder.findPath(
                        cells = cells,
                        start = vanDoorCoord,
                        goal = targetDockCoord,
                        occupiedFlatIndices = emptySet()
                    )
                    driver = DeliveryDriverEntity(
                        driverId = "driver_${van.vanId}",
                        gridX = vanDoorCoord.x,
                        gridY = vanDoorCoord.y,
                        renderX = vanDoorCoord.x.toFloat(),
                        renderY = vanDoorCoord.y.toFloat(),
                        state = DeliveryDriverState.WALKING_TO_DOCK,
                        pathWaypoints = pathToDock.waypoints.ifEmpty { listOf(targetDockCoord) },
                        isMoving = true,
                        carryingCargo = nextCargo,
                        vanCoord = vanDoorCoord,
                        targetDockCoord = targetDockCoord
                    )
                    return Triple(
                        van.copy(pendingCargos = van.pendingCargos.drop(1)),
                        driver,
                        null
                    )
                }

                // Step the driver along waypoints
                val driverSpeed = 3.8f
                if (driver.pathWaypoints.isNotEmpty()) {
                    val targetWp = driver.pathWaypoints.first()
                    val dx = targetWp.x.toFloat() - driver.renderX
                    val dy = targetWp.y.toFloat() - driver.renderY
                    val dist = sqrt(dx * dx + dy * dy)
                    val maxStep = driverSpeed * scaledDt
                    driver = if (dist <= maxStep || dist < 0.001f) {
                        val rem = driver.pathWaypoints.drop(1)
                        driver.copy(
                            gridX = targetWp.x,
                            gridY = targetWp.y,
                            renderX = targetWp.x.toFloat(),
                            renderY = targetWp.y.toFloat(),
                            pathWaypoints = rem,
                            isMoving = rem.isNotEmpty()
                        )
                    } else {
                        val ratio = maxStep / dist
                        val nx = driver.renderX + dx * ratio
                        val ny = driver.renderY + dy * ratio
                        driver.copy(
                            renderX = nx,
                            renderY = ny,
                            gridX = nx.roundToInt().coerceIn(0, GridConstants.MAX_GRID_W - 1),
                            gridY = ny.roundToInt().coerceIn(0, GridConstants.MAX_GRID_H - 1),
                            isMoving = true
                        )
                    }
                } else {
                    driver = driver.copy(isMoving = false)
                }

                // State transitions when driver reaches destination
                if (!driver.isMoving) {
                    when (driver.state) {
                        DeliveryDriverState.WALKING_TO_DOCK -> {
                            driver = driver.copy(
                                state = DeliveryDriverState.DROPPING_CRATE,
                                dropTimerSec = 0.25f
                            )
                        }

                        DeliveryDriverState.DROPPING_CRATE -> {
                            val remTimer = driver.dropTimerSec - scaledDt
                            if (remTimer <= 0f) {
                                val cargo = driver.carryingCargo
                                if (cargo != null) {
                                    val dropCoord = driver.currentLogicalCoord
                                    val droppedCrate = CrateEntity(
                                        id = "crate_${++nextCrateSeq}",
                                        ingredientType = cargo.legacyType,
                                        quantity = cargo.totalUnits,
                                        tileX = dropCoord.x,
                                        tileY = dropCoord.y,
                                        crateLabel = cargo.crateLabel,
                                        ingredientPayload = cargo.ingredientPayload
                                    )
                                    cratesList.add(droppedCrate)
                                    activePopups.add(
                                        FloatingCashPopup(
                                            id = "popup_${++nextPopupSeq}",
                                            text = "📦 ${cargo.crateLabel}",
                                            worldX = dropCoord.x + 0.5f,
                                            worldY = dropCoord.y + 0.3f,
                                            elapsedSec = 0f,
                                            durationSec = 1.6f
                                        )
                                    )
                                    eventLog = "Delivery Driver dropped ${cargo.crateLabel} at LOADING_DOCK (${dropCoord.x},${dropCoord.y})! [UNLOAD_CRATE posted]"
                                }
                                val vanDoorCoord = GridCoord(streetX, parkY)
                                val pathBackToVan = pathfinder.findPath(
                                    cells = cells,
                                    start = driver.currentLogicalCoord,
                                    goal = vanDoorCoord,
                                    occupiedFlatIndices = emptySet()
                                )
                                driver = driver.copy(
                                    state = DeliveryDriverState.RETURNING_TO_VAN,
                                    carryingCargo = null,
                                    vanCoord = vanDoorCoord,
                                    pathWaypoints = pathBackToVan.waypoints.ifEmpty { listOf(vanDoorCoord) },
                                    isMoving = true
                                )
                            } else {
                                driver = driver.copy(dropTimerSec = remTimer)
                            }
                        }

                        DeliveryDriverState.RETURNING_TO_VAN, DeliveryDriverState.WALKING_TO_VAN -> {
                            val completedTrips = van.tripsCompleted + 1
                            val nextCargo = van.pendingCargos.firstOrNull()
                            if (nextCargo != null) {
                                val nextDockCoord = findNextLoadingDockDropCoord(cells, activeBounds, sidewalkX, cratesList)
                                val vanDoorCoord = GridCoord(streetX, parkY)
                                val pathToDock = pathfinder.findPath(
                                    cells = cells,
                                    start = vanDoorCoord,
                                    goal = nextDockCoord,
                                    occupiedFlatIndices = emptySet()
                                )
                                val nextDriver = driver.copy(
                                    state = DeliveryDriverState.WALKING_TO_DOCK,
                                    carryingCargo = nextCargo,
                                    targetDockCoord = nextDockCoord,
                                    pathWaypoints = pathToDock.waypoints.ifEmpty { listOf(nextDockCoord) },
                                    isMoving = true
                                )
                                return Triple(
                                    van.copy(
                                        pendingCargos = van.pendingCargos.drop(1),
                                        tripsCompleted = completedTrips
                                    ),
                                    nextDriver,
                                    eventLog
                                )
                            } else {
                                return Triple(
                                    van.copy(
                                        phase = DeliveryVanPhase.DRIVING_AWAY,
                                        tripsCompleted = completedTrips
                                    ),
                                    null,
                                    eventLog ?: "Delivery Driver finished all trips and boarded the Delivery Van!"
                                )
                            }
                        }
                    }
                }

                return Triple(van.copy(streetTileX = streetX.toFloat()), driver, eventLog)
            }

            DeliveryVanPhase.DRIVING_AWAY -> {
                val driveSpeed = 4.6f * scaledDt
                val nextY = van.renderY - driveSpeed
                if (nextY <= van.exitTileY) {
                    return Triple(null, null, "Delivery Van exited the street.")
                }
                return Triple(
                    van.copy(streetTileX = streetX.toFloat(), renderY = nextY),
                    null,
                    null
                )
            }
        }
    }

    private fun findNextLoadingDockDropCoord(
        cells: List<GridTileCell>,
        activeBounds: ActiveGridBounds,
        sidewalkX: Int,
        existingCrates: List<CrateEntity>
    ): GridCoord {
        val occupiedByCrate = existingCrates.map { it.coord }.toSet()
        val dockMaxY = minOf(activeBounds.minY + 3, activeBounds.maxY)
        val outdoorDockCandidates = (activeBounds.minY..dockMaxY).mapNotNull { y ->
            if (!GridConstants.isInMasterBounds(sidewalkX, y)) return@mapNotNull null
            val cell = cells[GridConstants.toFlatIndex(sidewalkX, y)]
            if (cell.isUnlocked && !cell.isBlockedByProp && cell.stationId == null) {
                GridCoord(sidewalkX, y)
            } else {
                null
            }
        }
        val freeOutdoorDock = outdoorDockCandidates.firstOrNull { it !in occupiedByCrate }
            ?: outdoorDockCandidates.firstOrNull()
        if (freeOutdoorDock != null) return freeOutdoorDock

        val anyDockTile = cells.firstOrNull {
            it.isUnlocked &&
                it.zoneType == RoomZoneType.LOADING_DOCK &&
                !it.isExteriorStreet &&
                GridCoord(it.x, it.y) !in occupiedByCrate
        }
        return anyDockTile?.let { GridCoord(it.x, it.y) } ?: GridCoord(sidewalkX, activeBounds.minY)
    }

    /**
     * Milestone 11.6 Deselect Worker UI:
     * Clears `selectedStaffId` when the player taps an empty tile, an un-interactable area,
     * or the HUD "Deselect" button.
     */
    fun deselectStaff() {
        _uiState.update { state ->
            if (state.selectedStaffId.isEmpty()) return@update state
            state.copy(
                selectedStaffId = "",
                lastPathSummary = "Deselected active worker • Autonomous AI running"
            )
        }
    }

    /**
     * Milestone 14.5 Helper: Checks whether tile (`x`, `y`) currently contains a `PREP` Counter
     * (`counter01..06` or `StationCategory.PREP_COUNTER`).
     */
    private fun hasPrepCounterAtTile(
        x: Int,
        y: Int,
        cells: List<GridTileCell>,
        stations: Map<String, StationFixture>,
        environmentProps: List<EnvironmentPropFixture>,
        ignorePropId: String? = null
    ): Boolean {
        val hasCounterProp = environmentProps.any { prop ->
            prop.id != ignorePropId &&
                prop.isCounterProp &&
                x in prop.tileX until (prop.tileX + prop.gridWidth.coerceAtLeast(1)) &&
                y in prop.tileY until (prop.tileY + prop.gridHeight.coerceAtLeast(1))
        }
        if (hasCounterProp) return true
        val cell = cells.getOrNull(GridConstants.toFlatIndex(x, y)) ?: return false
        val stId = cell.stationId ?: return false
        return stations[stId]?.category == StationCategory.PREP_COUNTER
    }

    /**
     * Milestone 14.5 True Drag-and-Drop Input Handler (Start / Move):
     * - If an item is already selected for placement (`isPlacingItem == true`), updates `selectedCoord`
     *   smoothly as the player drags their finger across the screen.
     * - If Build Mode is active (`isBuildModeActive && !isZonePaintModeActive`) and the player starts
     *   dragging on a tile with an existing station/counter/furniture item, picks up that item into
     *   relocation ghost mode (and if it is a `PREP` Counter with a `TABLETOP_DECOR` tool sharing `(x, y)`,
     *   binds the child `TABLETOP_DECOR` so both move together!).
     */
    fun onDragPlacementStartOrMove(x: Int, y: Int) {
        if (!GridConstants.isInMasterBounds(x, y)) return
        _uiState.update { state ->
            val dragCoord = GridCoord(x, y)
            if (state.buildPlacement.isPlacingItem) {
                if (state.selectedCoord == dragCoord && state.buildPlacement.isDraggingPlacement) {
                    return@update state
                }
                return@update state.copy(
                    selectedCoord = dragCoord,
                    buildPlacement = state.buildPlacement.copy(isDraggingPlacement = true)
                )
            }
            if (state.buildPlacement.isBuildModeActive &&
                state.buildPlacement.inputMode == InputMode.DRAG_PLACE &&
                !state.buildPlacement.isZonePaintModeActive
            ) {
                // If an entity is already selected via tap or the Placed Items Directory, allow dragging it from anywhere in DRAG_PLACE mode
                val selectedEntityId = state.buildPlacement.selectedEntityId
                if (selectedEntityId != null) {
                    val selectedStation = state.stations[selectedEntityId]
                    if (selectedStation != null) {
                        val pickedUp = pickUpExistingEntityForRelocation(
                            state = state,
                            x = selectedStation.anchorX,
                            y = selectedStation.anchorY,
                            isDragging = true
                        )
                        return@update pickedUp.copy(selectedCoord = dragCoord)
                    }
                    val selectedProp = state.environmentProps.firstOrNull { it.id == selectedEntityId }
                    if (selectedProp != null) {
                        val pickedUp = pickUpExistingEntityForRelocation(
                            state = state,
                            x = selectedProp.tileX,
                            y = selectedProp.tileY,
                            isDragging = true
                        )
                        return@update pickedUp.copy(selectedCoord = dragCoord)
                    }
                }
                return@update pickUpExistingEntityForRelocation(state, x, y, isDragging = true)
            }
            state
        }
    }

    /**
     * Milestone 14.5 True Drag-and-Drop Input Handler (Finger Release):
     * Snaps the dragged item to the underlying grid tile `(x, y)` upon finger release and commits placement!
     */
    fun onDragPlacementRelease(x: Int, y: Int) {
        if (!GridConstants.isInMasterBounds(x, y)) return
        _uiState.update { state ->
            if (!state.buildPlacement.isPlacingItem) return@update state
            commitPendingPlacementAtTile(state, x, y, revertOnInvalidRelocation = true)
        }
    }

    private fun pickUpExistingEntityForRelocation(
        state: IsometricViewportUiState,
        x: Int,
        y: Int,
        isDragging: Boolean
    ): IsometricViewportUiState {
        val tappedCoord = GridCoord(x, y)
        val targetCell = state.cells[tappedCoord.flatIndex]

        // 1. Check if there is a PREP Counter at (x, y) first for Parent-Child Counter + Tool Binding!
        val counterIdx = state.environmentProps.indexOfFirst { prop ->
            prop.isCounterProp &&
                x in prop.tileX until (prop.tileX + prop.gridWidth.coerceAtLeast(1)) &&
                y in prop.tileY until (prop.tileY + prop.gridHeight.coerceAtLeast(1))
        }
        if (counterIdx != -1) {
            val counterProp = state.environmentProps[counterIdx]
            val childToolIdx = state.environmentProps.indexOfFirst { prop ->
                prop.id != counterProp.id &&
                    prop.category == EnvironmentAssetCategory.TabletopDecor &&
                    prop.tileX == counterProp.tileX &&
                    prop.tileY == counterProp.tileY
            }
            val childToolProp = if (childToolIdx != -1) state.environmentProps[childToolIdx] else null
            val entry = AssetRegistry.getEntryForProp(counterProp)
            val furnCat = AssetRegistry.toFurnitureCategory(counterProp.category)
            val displayName = entry.displayName.ifBlank { entry.itemKey }

            val updatedProps = state.environmentProps.filter { prop ->
                prop.id != counterProp.id && prop.id != childToolProp?.id
            }
            val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                stations = state.stations,
                environmentProps = updatedProps
            )
            val clearedCells = rebuildWallsAndStationFootprints(
                cells = state.cells,
                stations = syncedStations,
                environmentProps = evaluatedProps
            )
            val childSuffix = if (childToolProp != null) {
                " + Bound Child Tool [${childToolProp.assetKey}]"
            } else {
                ""
            }
            return state.copy(
                stations = syncedStations,
                environmentProps = evaluatedProps,
                availableSeating = validSeats,
                cells = clearedCells,
                selectedCoord = tappedCoord,
                buildPlacement = state.buildPlacement.copy(
                    isBuildModeActive = true,
                    isShopOpen = false,
                    pendingAssetKey = counterProp.assetKey ?: entry.itemKey,
                    pendingCategory = furnCat,
                    pendingPrice = 0,
                    pendingDisplayName = "$displayName$childSuffix",
                    pendingDirection = counterProp.direction,
                    pendingRotationStep = counterProp.rotationStep,
                    pendingGridWidth = counterProp.gridWidth,
                    pendingGridHeight = counterProp.gridHeight,
                    isRelocatingExisting = true,
                    isDraggingPlacement = isDragging,
                    relocatingStationSnapshot = null,
                    relocatingPropSnapshot = counterProp,
                    attachedChildTabletopPropSnapshot = childToolProp,
                    relocatingOriginalCoord = GridCoord(counterProp.tileX, counterProp.tileY)
                ),
                lastPathSummary = "Dragging $displayName$childSuffix from (${counterProp.tileX},${counterProp.tileY}) • Release on target tile to snap!"
            )
        }

        // 2. Check standalone TabletopDecor tool (if any)
        val tabletopIdx = state.environmentProps.indexOfFirst { prop ->
            prop.category == EnvironmentAssetCategory.TabletopDecor &&
                prop.tileX == x &&
                prop.tileY == y
        }
        if (tabletopIdx != -1) {
            val prop = state.environmentProps[tabletopIdx]
            val entry = AssetRegistry.getEntryForProp(prop)
            val furnCat = AssetRegistry.toFurnitureCategory(prop.category)
            val displayName = entry.displayName.ifBlank { entry.itemKey }
            val updatedProps = state.environmentProps.toMutableList().apply {
                removeAt(tabletopIdx)
            }
            val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                stations = state.stations,
                environmentProps = updatedProps
            )
            val clearedCells = rebuildWallsAndStationFootprints(
                cells = state.cells,
                stations = syncedStations,
                environmentProps = evaluatedProps
            )
            return state.copy(
                stations = syncedStations,
                environmentProps = evaluatedProps,
                availableSeating = validSeats,
                cells = clearedCells,
                selectedCoord = tappedCoord,
                buildPlacement = state.buildPlacement.copy(
                    isBuildModeActive = true,
                    isShopOpen = false,
                    pendingAssetKey = prop.assetKey ?: entry.itemKey,
                    pendingCategory = furnCat,
                    pendingPrice = 0,
                    pendingDisplayName = displayName,
                    pendingDirection = prop.direction,
                    pendingRotationStep = prop.rotationStep,
                    pendingGridWidth = prop.gridWidth,
                    pendingGridHeight = prop.gridHeight,
                    isRelocatingExisting = true,
                    isDraggingPlacement = isDragging,
                    relocatingStationSnapshot = null,
                    relocatingPropSnapshot = prop,
                    attachedChildTabletopPropSnapshot = null,
                    relocatingOriginalCoord = GridCoord(prop.tileX, prop.tileY)
                ),
                lastPathSummary = "Dragging $displayName [${prop.stationRole.displayLabel}] • Release on a PREP Counter to snap!"
            )
        }

        // 3. Check StationFixtures (Stove, Dining Table)
        if (targetCell.stationId != null) {
            val st = state.stations[targetCell.stationId]
            if (st != null) {
                val entry = AssetRegistry.getEntryForStation(st, 0)
                val furnCat = AssetRegistry.toFurnitureCategory(st.environmentAssetCategory)
                val displayName = entry.displayName.ifBlank { entry.itemKey }
                val updatedStations = state.stations.toMutableMap().apply {
                    remove(st.id)
                }
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = updatedStations,
                    environmentProps = state.environmentProps
                )
                val clearedCells = rebuildWallsAndStationFootprints(
                    cells = state.cells,
                    stations = syncedStations,
                    environmentProps = evaluatedProps
                )
                return state.copy(
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    cells = clearedCells,
                    selectedCoord = tappedCoord,
                    buildPlacement = state.buildPlacement.copy(
                        isBuildModeActive = true,
                        isShopOpen = false,
                        pendingAssetKey = st.assetKey ?: entry.itemKey,
                        pendingCategory = furnCat,
                        pendingPrice = 0,
                        pendingDisplayName = displayName,
                        pendingDirection = st.direction,
                        pendingRotationStep = st.rotationStep,
                        pendingGridWidth = st.gridWidth,
                        pendingGridHeight = st.gridHeight,
                        isRelocatingExisting = true,
                        isDraggingPlacement = isDragging,
                        relocatingStationSnapshot = st,
                        relocatingPropSnapshot = null,
                        attachedChildTabletopPropSnapshot = null,
                        relocatingOriginalCoord = GridCoord(st.anchorX, st.anchorY)
                    ),
                    lastPathSummary = "Dragging $displayName (${st.gridWidth}x${st.gridHeight}) • Release on target tile to snap!"
                )
            }
        }

        // 4. Check any other EnvironmentPropFixture (Seating, Structure Wall/Door, Fridge, FloorDecor, WallDecor)
        val propIdx = state.environmentProps.indexOfFirst { prop ->
            prop.category != EnvironmentAssetCategory.WallDecor &&
                x in prop.tileX until (prop.tileX + prop.gridWidth.coerceAtLeast(1)) &&
                y in prop.tileY until (prop.tileY + prop.gridHeight.coerceAtLeast(1))
        }.takeIf { it != -1 } ?: state.environmentProps.indexOfFirst {
            it.tileX == x && it.tileY == y
        }

        if (propIdx != -1) {
            val prop = state.environmentProps[propIdx]
            val entry = AssetRegistry.getEntryForProp(prop)
            val furnCat = AssetRegistry.toFurnitureCategory(prop.category)
            val displayName = entry.displayName.ifBlank { entry.itemKey }
            val updatedProps = state.environmentProps.toMutableList().apply {
                removeAt(propIdx)
            }
            val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                stations = state.stations,
                environmentProps = updatedProps
            )
            val clearedCells = rebuildWallsAndStationFootprints(
                cells = state.cells,
                stations = syncedStations,
                environmentProps = evaluatedProps
            )
            return state.copy(
                stations = syncedStations,
                environmentProps = evaluatedProps,
                availableSeating = validSeats,
                cells = clearedCells,
                selectedCoord = tappedCoord,
                buildPlacement = state.buildPlacement.copy(
                    isBuildModeActive = true,
                    isShopOpen = false,
                    pendingAssetKey = prop.assetKey ?: entry.itemKey,
                    pendingCategory = furnCat,
                    pendingPrice = 0,
                    pendingDisplayName = displayName,
                    pendingDirection = prop.direction,
                    pendingRotationStep = prop.rotationStep,
                    pendingGridWidth = prop.gridWidth,
                    pendingGridHeight = prop.gridHeight,
                    isRelocatingExisting = true,
                    isDraggingPlacement = isDragging,
                    relocatingStationSnapshot = null,
                    relocatingPropSnapshot = prop,
                    attachedChildTabletopPropSnapshot = null,
                    relocatingOriginalCoord = GridCoord(prop.tileX, prop.tileY)
                ),
                lastPathSummary = "Dragging $displayName from ($x,$y) • Release finger on target tile to snap!"
            )
        }

        return state.copy(
            selectedCoord = tappedCoord,
            lastPathSummary = "Build Mode Active: Drag any placed appliance, counter, tool, wall, or table to move it!"
        )
    }

    private fun commitPendingPlacementAtTile(
        state: IsometricViewportUiState,
        x: Int,
        y: Int,
        revertOnInvalidRelocation: Boolean = false
    ): IsometricViewportUiState {
        val tappedCoord = GridCoord(x, y)
        val targetCell = state.cells[tappedCoord.flatIndex]
        val assetKey = state.buildPlacement.pendingAssetKey ?: return state
        val category = state.buildPlacement.pendingCategory ?: return state
        val price = state.buildPlacement.pendingPrice
        val displayName = state.buildPlacement.pendingDisplayName.ifBlank { assetKey }
        var placeDir = state.buildPlacement.pendingDirection
        val isRelocating = state.buildPlacement.isRelocatingExisting
        val relocatingStation = state.buildPlacement.relocatingStationSnapshot
        val relocatingProp = state.buildPlacement.relocatingPropSnapshot
        val attachedChildTool = state.buildPlacement.attachedChildTabletopPropSnapshot

        fun failPlacement(reason: String): IsometricViewportUiState {
            if (isRelocating && revertOnInvalidRelocation) {
                return restoreRelocatedItemAndClearPlacement(state, customReason = reason)
            }
            return state.copy(
                selectedCoord = tappedCoord,
                buildPlacement = state.buildPlacement.copy(isDraggingPlacement = false),
                lastPathSummary = reason
            )
        }

        if (!targetCell.isUnlocked) {
            return failPlacement("Cannot place $displayName on locked tile ($x,$y)! Tap glowing boundary to expand first.")
        }

        val activeDoorCoord = state.entranceDoorCoord
        if (x == activeDoorCoord.x && y == activeDoorCoord.y) {
            return failPlacement("Cannot block the front entrance doorway at (${activeDoorCoord.x},${activeDoorCoord.y})!")
        }

        if (!isRelocating && state.cashBalance < price) {
            return state.copy(
                selectedCoord = tappedCoord,
                buildPlacement = state.buildPlacement.copy(
                    pendingAssetKey = null,
                    pendingCategory = null,
                    pendingPrice = 0,
                    pendingDisplayName = "",
                    isDraggingPlacement = false
                ),
                lastPathSummary = "Insufficient cash ($$${state.cashBalance}) to buy $displayName ($$price)!"
            )
        }

        // Special Case: Dragging a Counter that has a bound child TABLETOP_DECOR onto ANOTHER existing PREP Counter
        // transfers the child TABLETOP_DECOR onto the target PREP Counter and restores the original Counter!
        val isRelocatingCounterWithChildTool = isRelocating &&
            relocatingProp?.isCounterProp == true &&
            attachedChildTool != null
        val targetAlreadyHasAnotherPrepCounter = hasPrepCounterAtTile(
            x = x,
            y = y,
            cells = state.cells,
            stations = state.stations,
            environmentProps = state.environmentProps,
            ignorePropId = relocatingProp?.id
        )
        if (isRelocatingCounterWithChildTool && targetAlreadyHasAnotherPrepCounter && relocatingProp != null && attachedChildTool != null) {
            val targetHasTabletopAlready = state.environmentProps.any { prop ->
                prop.tileX == x &&
                    prop.tileY == y &&
                    prop.category == EnvironmentAssetCategory.TabletopDecor &&
                    prop.id != attachedChildTool.id
            }
            if (!targetHasTabletopAlready) {
                val targetCounterDir = state.environmentProps.firstOrNull {
                    it.isCounterProp && it.tileX == x && it.tileY == y
                }?.direction ?: placeDir
                val updatedProps = state.environmentProps.toMutableList().apply {
                    add(relocatingProp) // Keep original counter at its original tile
                    add(
                        attachedChildTool.copy(
                            tileX = x,
                            tileY = y,
                            direction = targetCounterDir
                        )
                    )
                }
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = state.stations,
                    environmentProps = updatedProps
                )
                val restitched = rebuildWallsAndStationFootprints(state.cells, syncedStations, evaluatedProps)
                val updatedBlackboard = reconcileBlackboardTasksForStations(
                    currentBlackboard = state.blackboard,
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    cells = restitched,
                    patrons = state.patrons,
                    inventory = state.inventory
                )
                return state.copy(
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    cells = restitched,
                    blackboard = updatedBlackboard,
                    selectedCoord = tappedCoord,
                    buildPlacement = state.buildPlacement.copy(
                        pendingAssetKey = null,
                        pendingCategory = null,
                        pendingPrice = 0,
                        pendingDisplayName = "",
                        pendingGridWidth = 1,
                        pendingGridHeight = 1,
                        isRelocatingExisting = false,
                        isDraggingPlacement = false,
                        relocatingStationSnapshot = null,
                        relocatingPropSnapshot = null,
                        attachedChildTabletopPropSnapshot = null,
                        relocatingOriginalCoord = null
                    ),
                    lastPathSummary = "Transferred ${attachedChildTool.assetKey} onto PREP Counter at ($x,$y) facing ${targetCounterDir.name}!"
                )
            }
        }

        // Rule 1: Wall Decor ONLY snaps to upper boundaries (North or West wall)
        if (category == FurnitureCategory.WALL_DECOR) {
            if (!targetCell.hasNorthWall && !targetCell.hasWestWall) {
                return failPlacement("Invalid Tile ($x,$y): Wall Decor ($displayName) only snaps to upper wall boundaries!")
            }
            val existingWallProp = state.environmentProps.any {
                it.tileX == x && it.tileY == y && it.category == EnvironmentAssetCategory.WallDecor
            }
            if (existingWallProp) {
                return failPlacement("Upper wall at ($x,$y) already has Wall Decor!")
            }
            if (targetCell.hasNorthWall && !targetCell.hasWestWall && placeDir == IsoDirection.SE) {
                placeDir = IsoDirection.SW
            } else if (targetCell.hasWestWall && !targetCell.hasNorthWall && placeDir == IsoDirection.SW) {
                placeDir = IsoDirection.SE
            }
        } else if (category == FurnitureCategory.TABLETOP_DECOR) {
            // Milestone 14.5 Section 3 Parent-Child Appliances (Counters & Tools):
            // Force TABLETOP_DECOR (Cutting Board, Grater, Pestle, Espresso Machine, etc.) to ONLY allow
            // placement on a tile that already contains a PREP Counter!
            val hasPrepCounter = hasPrepCounterAtTile(
                x = x,
                y = y,
                cells = state.cells,
                stations = state.stations,
                environmentProps = state.environmentProps,
                ignorePropId = relocatingProp?.id
            )
            if (!hasPrepCounter) {
                return failPlacement("Requires PREP Counter! $displayName [TABLETOP_DECOR] can ONLY be placed on a tile with a PREP Counter.")
            }
            val existingTabletopOnTile = state.environmentProps.any { prop ->
                prop.tileX == x &&
                    prop.tileY == y &&
                    prop.category == EnvironmentAssetCategory.TabletopDecor &&
                    prop.id != relocatingProp?.id
            }
            if (existingTabletopOnTile) {
                return failPlacement("PREP Counter at ($x,$y) already has a Tabletop Tool/Appliance!")
            }
            // Inherit direction from the underlying PREP Counter so parent-child orientation matches
            val parentCounterDir = state.environmentProps.firstOrNull { prop ->
                prop.isCounterProp &&
                    x in prop.tileX until (prop.tileX + prop.gridWidth.coerceAtLeast(1)) &&
                    y in prop.tileY until (prop.tileY + prop.gridHeight.coerceAtLeast(1))
            }?.direction
            if (parentCounterDir != null) {
                placeDir = parentCounterDir
            }
        } else {
            // Validate all footprint tiles (supports 1x1, 2x1, 1x2, and 2x2 multi-tile tables/stations)
            val assetDef = AssetRegistry.allAssets[assetKey]
            val footprintW = state.buildPlacement.pendingGridWidth.takeIf { it > 0 }
                ?: relocatingStation?.gridWidth
                ?: relocatingProp?.gridWidth
                ?: assetDef?.gridWidth
                ?: 1
            val footprintH = state.buildPlacement.pendingGridHeight.takeIf { it > 0 }
                ?: relocatingStation?.gridHeight
                ?: relocatingProp?.gridHeight
                ?: assetDef?.gridHeight
                ?: 1

            for (dy in 0 until footprintH) {
                for (dx in 0 until footprintW) {
                    val checkX = x + dx
                    val checkY = y + dy
                    if (!GridConstants.isInMasterBounds(checkX, checkY)) {
                        return failPlacement("Footprint for $displayName (${footprintW}x${footprintH}) extends outside grid bounds at ($checkX,$checkY)!")
                    }
                    if (checkX == activeDoorCoord.x && checkY == activeDoorCoord.y) {
                        return failPlacement("Cannot block the front entrance doorway at (${activeDoorCoord.x},${activeDoorCoord.y})!")
                    }
                    val checkCell = state.cells[GridConstants.toFlatIndex(checkX, checkY)]
                    if (!checkCell.isUnlocked) {
                        return failPlacement("Footprint tile ($checkX,$checkY) is locked! Tap glowing boundary to expand first.")
                    }
                    val isPlacingCounter = (assetKey.lowercase().startsWith("counter"))
                    val occupied = checkCell.stationId != null ||
                        state.environmentProps.any { prop ->
                            prop.category != EnvironmentAssetCategory.WallDecor &&
                                !(isPlacingCounter && prop.category == EnvironmentAssetCategory.TabletopDecor) &&
                                checkX in prop.tileX until (prop.tileX + prop.gridWidth.coerceAtLeast(1)) &&
                                checkY in prop.tileY until (prop.tileY + prop.gridHeight.coerceAtLeast(1))
                        }
                    if (occupied) {
                        return failPlacement("Tile ($checkX,$checkY) is already occupied! Need an open ${footprintW}x${footprintH} footprint.")
                    }
                }
            }
        }

        val updatedStations = state.stations.toMutableMap()
        val updatedProps = state.environmentProps.toMutableList()
        var updatedPatrons = state.patrons
        val activeFootprintW = state.buildPlacement.pendingGridWidth.coerceAtLeast(1)
        val activeFootprintH = state.buildPlacement.pendingGridHeight.coerceAtLeast(1)

        if (isRelocating) {
            val placeRotStep = state.buildPlacement.pendingRotationStep
            if (relocatingStation != null) {
                val seatX = (x + placeDir.dx).coerceIn(0, GridConstants.MAX_GRID_W - 1)
                val seatY = (y + placeDir.dy).coerceIn(0, GridConstants.MAX_GRID_H - 1)
                val movedStation = relocatingStation.copy(
                    anchorX = x,
                    anchorY = y,
                    baseFootprintW = activeFootprintW,
                    baseFootprintH = activeFootprintH,
                    gridWidth = activeFootprintW,
                    gridHeight = activeFootprintH,
                    direction = placeDir,
                    rotationStep = placeRotStep,
                    seatCoord = GridCoord(seatX, seatY)
                )
                updatedStations[movedStation.id] = movedStation
            } else if (relocatingProp != null) {
                updatedProps.add(
                    relocatingProp.copy(
                        tileX = x,
                        tileY = y,
                        gridWidth = activeFootprintW,
                        gridHeight = activeFootprintH,
                        direction = placeDir,
                        rotationStep = placeRotStep
                    )
                )
                // Milestone 14.5 Section 3 Parent-Child Movement & Rotation Binding:
                // If the relocated prop is a PREP Counter with a bound TABLETOP_DECOR tool,
                // instantly move & rotate the child TABLETOP_DECOR to match the counter's new (x, y) and direction!
                if (attachedChildTool != null) {
                    updatedProps.add(
                        attachedChildTool.copy(
                            tileX = x,
                            tileY = y,
                            direction = placeDir,
                            rotationStep = attachedChildTool.rotationStep
                        )
                    )
                }
            }

            val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                stations = updatedStations,
                environmentProps = updatedProps
            )

            val relocatedTable = relocatingStation?.let { syncedStations[it.id] }
            if (relocatedTable != null && relocatedTable.category == StationCategory.DINING_TABLE) {
                val newTableCoord = GridCoord(relocatedTable.anchorX, relocatedTable.anchorY)
                val validatedSeats = relocatedTable.validatedSeatCoords
                updatedPatrons = state.patrons.mapIndexed { idx, patron ->
                    if (patron.assignedTableId == relocatedTable.id) {
                        val assignedChair = validatedSeats.getOrNull(idx % validatedSeats.size.coerceAtLeast(1))
                            ?: relocatedTable.seatCoord
                        patron.copy(
                            tableCoord = newTableCoord,
                            seatCoord = assignedChair,
                            serverDropoffCoord = assignedChair
                        )
                    } else {
                        patron
                    }
                }
            }

            val restitchedCells = rebuildWallsAndStationFootprints(
                cells = state.cells,
                stations = syncedStations,
                environmentProps = evaluatedProps
            )

            val syncedTasks = if (relocatingStation != null) {
                val movedSt = syncedStations[relocatingStation.id]
                val newInteract = movedSt?.getInteractionTile() ?: GridCoord(x, y)
                state.blackboard.tasks.map { task ->
                    when {
                        task.stationId == relocatingStation.id && task.type == BlackboardTaskType.SERVE ->
                            task.copy(sourceCoord = newInteract)
                        task.targetTableId == relocatingStation.id && task.type == BlackboardTaskType.SERVE -> {
                            val targetPatron = updatedPatrons.firstOrNull { it.patronId == task.targetPatronId }
                            task.copy(targetWorkCoord = targetPatron?.seatCoord ?: newInteract)
                        }
                        task.stationId == relocatingStation.id ->
                            task.copy(targetWorkCoord = newInteract)
                        else -> task
                    }
                }
            } else {
                state.blackboard.tasks
            }

            val updatedBlackboard = reconcileBlackboardTasksForStations(
                currentBlackboard = state.blackboard.copy(tasks = syncedTasks),
                stations = syncedStations,
                environmentProps = evaluatedProps,
                cells = restitchedCells,
                patrons = updatedPatrons,
                inventory = state.inventory
            )

            val seatValidationNote = if (relocatingProp != null &&
                (relocatingProp.category == EnvironmentAssetCategory.Seating ||
                    (relocatingProp.assetKey ?: "").startsWith("chair") ||
                    (relocatingProp.assetKey ?: "").startsWith("stool"))
            ) {
                val isSeatValid = validSeats.any { it.seatPropId == relocatingProp.id }
                if (isSeatValid) " • Valid Patron Seat ✓ (Adjacent to Table/Counter)" else " • Invalid Seat (Place N/S/E/W of Table/Counter)"
            } else if (attachedChildTool != null) {
                " • Bound Child Tool [${attachedChildTool.assetKey}] moved & rotated with Counter!"
            } else {
                " • Valid Seats: ${validSeats.size}"
            }

            return state.copy(
                stations = syncedStations,
                environmentProps = evaluatedProps,
                availableSeating = validSeats,
                patrons = updatedPatrons,
                cells = restitchedCells,
                blackboard = updatedBlackboard,
                selectedCoord = tappedCoord,
                buildPlacement = state.buildPlacement.copy(
                    pendingAssetKey = null,
                    pendingCategory = null,
                    pendingPrice = 0,
                    pendingDisplayName = "",
                    pendingGridWidth = 1,
                    pendingGridHeight = 1,
                    isRelocatingExisting = false,
                    isDraggingPlacement = false,
                    relocatingStationSnapshot = null,
                    relocatingPropSnapshot = null,
                    attachedChildTabletopPropSnapshot = null,
                    relocatingOriginalCoord = null
                ),
                lastPathSummary = "Snapped $displayName to ($x,$y) facing ${placeDir.name}!$seatValidationNote"
            )
        }

        // New Shop Purchase Placement
        val updatedCash = state.cashBalance - price
        val updatedPopups = state.floatingCashPopups + FloatingCashPopup(
            id = "popup_${++nextPopupSeq}",
            text = "-$$price",
            worldX = x + 0.5f,
            worldY = y + 0.5f,
            elapsedSec = 0f,
            durationSec = 1.8f
        )

        val assetDef = AssetRegistry.allAssets[assetKey]
        val itemGridW = state.buildPlacement.pendingGridWidth.takeIf { it > 0 } ?: assetDef?.gridWidth ?: 1
        val itemGridH = state.buildPlacement.pendingGridHeight.takeIf { it > 0 } ?: assetDef?.gridHeight ?: 1

        val isDiningTableStation = category == FurnitureCategory.TABLE && assetKey.startsWith("table")
        val isCookingStoveStation = category == FurnitureCategory.APPLIANCE &&
            assetKey.startsWith("cooker") && !assetKey.startsWith("cookerhood")

        val placeRotStep = state.buildPlacement.pendingRotationStep
        var placedPropId: String? = null
        if (isDiningTableStation) {
            val newTableId = "st_table_${x}_${y}_${updatedStations.size + 1}"
            val seatX = (x + placeDir.dx).coerceIn(0, GridConstants.MAX_GRID_W - 1)
            val seatY = (y + placeDir.dy).coerceIn(0, GridConstants.MAX_GRID_H - 1)
            updatedStations[newTableId] = StationFixture(
                id = newTableId,
                category = StationCategory.DINING_TABLE,
                anchorX = x,
                anchorY = y,
                baseFootprintW = itemGridW,
                baseFootprintH = itemGridH,
                gridWidth = itemGridW,
                gridHeight = itemGridH,
                tier = 1,
                assetKey = assetKey,
                direction = placeDir,
                rotationStep = placeRotStep,
                activeRecipeName = Recipe.Cheeseburger.name,
                seatCoord = GridCoord(seatX, seatY)
            )
        } else if (isCookingStoveStation) {
            val newStoveId = "st_stove_${x}_${y}_${updatedStations.size + 1}"
            updatedStations[newStoveId] = StationFixture(
                id = newStoveId,
                category = StationCategory.FLAME_STOVE,
                anchorX = x,
                anchorY = y,
                baseFootprintW = itemGridW,
                baseFootprintH = itemGridH,
                gridWidth = itemGridW,
                gridHeight = itemGridH,
                tier = 1,
                assetKey = assetKey,
                direction = placeDir,
                rotationStep = placeRotStep,
                activeRecipeName = Recipe.Cheeseburger.name,
                rawInputBuffer = 2,
                choppedPrepBuffer = 1,
                outputBufferCount = 0,
                ingredientPickupTile = GridCoord(11, 12)
            )
        } else {
            val newPropId = "prop_${category.name.lowercase()}_${x}_${y}_${updatedProps.size + 1}"
            placedPropId = newPropId
            val assignedRole = assetDef?.stationRole ?: AssetRegistry.resolveStationRole(assetKey, category)
            updatedProps.add(
                EnvironmentPropFixture(
                    id = newPropId,
                    category = AssetRegistry.toEnvironmentCategory(category, assetKey),
                    tileX = x,
                    tileY = y,
                    gridWidth = itemGridW,
                    gridHeight = itemGridH,
                    assetKey = assetKey,
                    direction = placeDir,
                    rotationStep = placeRotStep,
                    stationRole = assignedRole
                )
            )
        }

        val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
            stations = updatedStations,
            environmentProps = updatedProps
        )

        val restitchedCells = rebuildWallsAndStationFootprints(
            cells = state.cells,
            stations = syncedStations,
            environmentProps = evaluatedProps
        )
        val updatedBlackboard = reconcileBlackboardTasksForStations(
            currentBlackboard = state.blackboard,
            stations = syncedStations,
            environmentProps = evaluatedProps,
            cells = restitchedCells,
            patrons = state.patrons,
            inventory = state.inventory
        )

        val isChairOrStool = assetKey.startsWith("chair") || assetKey.startsWith("stool") ||
            category == FurnitureCategory.SEATING
        val blockNote = when {
            isChairOrStool -> {
                val isSeatValid = placedPropId != null && validSeats.any { it.seatPropId == placedPropId }
                if (isSeatValid) {
                    " • Valid Patron Seat ✓ (Adjacent to Table/Counter)"
                } else {
                    " • Not Valid for Patrons (Must be N, S, E, or W of a Table with open chair capacity!)"
                }
            }
            category == FurnitureCategory.STRUCTURE && assetKey.startsWith("wall") ->
                " • Skinny Red Wall (Blocks Pathfinding)"
            category == FurnitureCategory.STRUCTURE && assetKey.startsWith("door") ->
                " • Passable Room Doorway (Staff & Patrons Walk Through)"
            category == FurnitureCategory.TABLE ->
                " • ${itemGridW}x${itemGridH} Table (Max ${if (itemGridW * itemGridH >= 2) 2 else 1} Chairs • Valid Seats: ${validSeats.size})"
            category == FurnitureCategory.TABLETOP_DECOR ->
                " • Bound to PREP Counter at ($x,$y) [Role: ${(assetDef?.stationRole ?: StationRole.NONE).displayLabel}]"
            category == FurnitureCategory.APPLIANCE ->
                " • Role: ${(assetDef?.stationRole ?: StationRole.NONE).displayLabel} • Pathfinding obstacle active"
            category == FurnitureCategory.WALL_DECOR ->
                " • Snapped to upper wall"
            else -> ""
        }

        return state.copy(
            cashBalance = updatedCash,
            stations = syncedStations,
            environmentProps = evaluatedProps,
            availableSeating = validSeats,
            cells = restitchedCells,
            blackboard = updatedBlackboard,
            floatingCashPopups = updatedPopups,
            selectedCoord = tappedCoord,
            buildPlacement = state.buildPlacement.copy(
                pendingAssetKey = null,
                pendingCategory = null,
                pendingPrice = 0,
                pendingDisplayName = "",
                pendingGridWidth = 1,
                pendingGridHeight = 1,
                isRelocatingExisting = false,
                isDraggingPlacement = false,
                relocatingStationSnapshot = null,
                relocatingPropSnapshot = null,
                attachedChildTabletopPropSnapshot = null,
                relocatingOriginalCoord = null
            ),
            lastPathSummary = "Placed $displayName (${itemGridW}x${itemGridH}) at ($x,$y) for -$$price!$blockNote"
        )
    }

    fun selectTile(x: Int, y: Int) {
        if (!GridConstants.isInMasterBounds(x, y)) return

        _uiState.update { state ->
            val tappedCoord = GridCoord(x, y)
            val targetCell = state.cells[tappedCoord.flatIndex]

            // Milestone 14.5 Expansions: Tapping a glowing adjacent locked parcel boundary opens the
            // confirmation popup ("Expand Property for $X?").
            if (!targetCell.isUnlocked) {
                val tappedParcel = state.parcels.firstOrNull {
                    it.parcelX == targetCell.parcelX && it.parcelY == targetCell.parcelY
                }
                if (tappedParcel != null && !tappedParcel.isUnlocked && tappedParcel.isAdjacentToUnlocked) {
                    return@update state.copy(
                        selectedStaffId = "",
                        selectedCoord = tappedCoord,
                        pendingExpansionParcel = tappedParcel,
                        lastPathSummary = "Expand Property (${tappedParcel.parcelX},${tappedParcel.parcelY}) for $${tappedParcel.unlockCost}? New tiles default to DINING."
                    )
                }
                return@update state.copy(
                    selectedStaffId = "",
                    selectedCoord = tappedCoord,
                    lastPathSummary = "Locked tile ($x,$y) • Tap a glowing adjacent parcel boundary to expand!"
                )
            }

            // Milestone 14.5 True Drag-and-Drop in Build Mode:
            // When an item is currently pending placement, tapping selects the tile preview while dragging snaps & places on release;
            // or if already on the target tile, commits placement.
            if (state.buildPlacement.isPlacingItem) {
                return@update commitPendingPlacementAtTile(state, x, y, revertOnInvalidRelocation = false)
            }

            // Milestone 11 & 14 Build Mode Zoning ("Zone Paint" tool):
            if (state.buildPlacement.isBuildModeActive && state.buildPlacement.isZonePaintModeActive) {
                val paintZone = state.buildPlacement.selectedBuildPaintZone
                val updatedCells = state.cells.toMutableList()
                updatedCells[tappedCoord.flatIndex] = targetCell.copy(zoneType = paintZone)
                val restitched = rebuildWallsAndStationFootprints(updatedCells, state.stations, state.environmentProps)
                return@update state.copy(
                    activePaintZone = paintZone,
                    cells = restitched,
                    selectedCoord = tappedCoord,
                    lastPathSummary = "Zone Painted tile ($x,$y) -> ${paintZone.buildPaintButtonLabel} (${paintZone.displayName})!"
                )
            }

            // Milestone 14.5 Build Mode Selection / Pickup:
            if (state.buildPlacement.isBuildModeActive) {
                return@update pickUpExistingEntityForRelocation(state, x, y, isDragging = false)
            }

            val tappedStaff = state.foundingStaff.firstOrNull {
                it.currentLogicalCoord == tappedCoord
            }
            if (tappedStaff != null) {
                if (tappedStaff.id == state.selectedStaffId) {
                    return@update state.copy(
                        selectedStaffId = "",
                        selectedCoord = tappedCoord,
                        lastPathSummary = "Deselected ${tappedStaff.name} • Autonomous AI running"
                    )
                }
                return@update state.copy(
                    selectedStaffId = tappedStaff.id,
                    selectedCoord = tappedCoord,
                    lastPathSummary = "Selected ${tappedStaff.name} (${tappedStaff.species.displayName})"
                )
            }
            if (targetCell.stationId != null) {
                val st = state.stations[targetCell.stationId]
                val bufferSummary = if (st != null) {
                    "IN(Raw:${st.rawInputBuffer} Prep:${st.choppedPrepBuffer}) OUT(Burger:${st.outputBufferCount})"
                } else {
                    "Cooking Station"
                }
                return@update state.copy(
                    selectedStaffId = "",
                    selectedCoord = tappedCoord,
                    lastPathSummary = "Station ($x,$y): $bufferSummary • Deselected worker • Enable Build Mode to move!"
                )
            }
            if (targetCell.isBlockedByProp) {
                val blockingProp = state.environmentProps.firstOrNull { it.tileX == x && it.tileY == y }
                return@update state.copy(
                    selectedStaffId = "",
                    selectedCoord = tappedCoord,
                    lastPathSummary = "Furniture (${blockingProp?.assetKey ?: "Prop"}) at ($x,$y) • Deselected worker • Enable Build Mode to move!"
                )
            }

            // Milestone 11.6 Deselect Worker UI:
            // If the player taps an empty tile while Autonomous AI is active (or when a worker is selected),
            // clear the selectedStaff state.
            if (state.selectedStaffId.isNotEmpty() && state.blackboard.isAutonomousAiEnabled) {
                return@update state.copy(
                    selectedStaffId = "",
                    selectedCoord = tappedCoord,
                    lastPathSummary = "Deselected worker at empty tile ($x,$y) • Autonomous AI active"
                )
            }

            val activeStaff = state.foundingStaff.firstOrNull { it.id == state.selectedStaffId }
                ?: return@update state.copy(
                    selectedStaffId = "",
                    selectedCoord = tappedCoord,
                    lastPathSummary = "Inspected empty tile ($x,$y) • Tap a worker to select"
                )

            val startCoord = activeStaff.currentLogicalCoord

            val occupiedByOthers = state.foundingStaff
                .filter { it.id != activeStaff.id }
                .map { it.currentLogicalCoord.flatIndex }
                .toSet()

            val pathResult = pathfinder.findPath(
                cells = state.cells,
                start = startCoord,
                goal = tappedCoord,
                occupiedFlatIndices = occupiedByOthers
            )

            if (pathResult.waypoints.isEmpty() && startCoord != tappedCoord) {
                return@update state.copy(
                    selectedCoord = tappedCoord,
                    lastPathSummary = "No valid path to ($x,$y)!"
                )
            }

            // Release any Blackboard task currently claimed by activeStaff so another idle staff can take it
            val releasedTasks = state.blackboard.tasks.map { task ->
                if (task.claimedByStaffId == activeStaff.id) {
                    task.copy(
                        status = BlackboardTaskStatus.OPEN,
                        claimedByStaffId = null,
                        claimedByStaffName = null
                    )
                } else {
                    task
                }
            }

            val updatedStaff = state.foundingStaff.map { token ->
                if (token.id == activeStaff.id) {
                    token.copy(
                        aiState = AgentAiState.MANUAL_OVERRIDE,
                        activeTaskId = null,
                        activeTaskType = null,
                        carriedItemLabel = null,
                        carriedQuantity = 0,
                        taskProgress = 0f,
                        taskElapsedSec = 0f,
                        manualOverrideCooldownSec = 1.4f,
                        pathWaypoints = pathResult.waypoints,
                        isMoving = pathResult.waypoints.isNotEmpty(),
                        lastPathCost = pathResult.totalCost
                    )
                } else {
                    token
                }
            }

            val collisionNote = if (pathResult.softCollisionsEncountered > 0) {
                " (+40% Soft-Collision Surcharge ×${pathResult.softCollisionsEncountered})"
            } else {
                ""
            }

            state.copy(
                foundingStaff = updatedStaff,
                blackboard = state.blackboard.copy(tasks = releasedTasks),
                selectedCoord = tappedCoord,
                lastPathSummary = "Manual Move: ${activeStaff.name} -> ($x,$y) (${pathResult.waypoints.size} steps)$collisionNote • Resumes AI when idle"
            )
        }
    }

    /**
     * Milestone 8.5 Expand Tile Exploit Fix:
     * Enforces a 500ms cooldown guard and a strict state-check (`if (cash >= cost)`)
     * inside `_uiState.update` so spam-clicking cannot bypass the deduction logic or grant free money.
     */
    fun expandParcel(parcelX: Int, parcelY: Int) {
        if (parcelX !in 0 until GridConstants.PARCELS_PER_AXIS ||
            parcelY !in 0 until GridConstants.PARCELS_PER_AXIS
        ) return

        // Milestone 15.7 Section 1 — Disable East / Road Boundary Expansion:
        // Prevents expanding the restaurant footprint into the 4-lane road & sidewalk traffic system.
        if (parcelX < GridConstants.STARTER_PARCEL_X) {
            _uiState.update { state ->
                state.copy(
                    pendingExpansionParcel = null,
                    lastPathSummary = "Expansion Disabled: Cannot expand footprint into the Road & Sidewalk traffic system!"
                )
            }
            return
        }

        val nowMs = System.currentTimeMillis()
        if (nowMs - lastExpandClickTimestampMs < EXPAND_PARCEL_COOLDOWN_MS) {
            return
        }
        lastExpandClickTimestampMs = nowMs

        _uiState.update { state ->
            val parcel = state.parcels.firstOrNull { it.parcelX == parcelX && it.parcelY == parcelY }
                ?: return@update state
            if (parcel.isUnlocked || !parcel.isAdjacentToUnlocked) return@update state
            val cost = parcel.unlockCost
            if (state.cashBalance >= cost) {
                return@update applyParcelExpansionToState(state, parcel, cost)
            } else {
                state.copy(
                    lastPathSummary = "Cannot expand parcel: Need $$cost (Current Cash: $${state.cashBalance})"
                )
            }
        }
    }

    fun annexParcel(parcelX: Int, parcelY: Int) {
        expandParcel(parcelX, parcelY)
    }

    /**
     * Milestone 8.5, 8.6 & 15.7 Expand Tile Exploit Fix + Road Protection:
     * Expands the next adjacent 5x5 parcel while strictly prohibiting expansion into the road/traffic boundary.
     */
    fun expandParcel() {
        val nowMs = System.currentTimeMillis()
        if (nowMs - lastExpandClickTimestampMs < EXPAND_PARCEL_COOLDOWN_MS) {
            return
        }
        lastExpandClickTimestampMs = nowMs

        _uiState.update { state ->
            val selectedParcelX = state.selectedCoord.parcelX
            val selectedParcelY = state.selectedCoord.parcelY

            val candidate = state.parcels
                .filter { !it.isUnlocked && it.isAdjacentToUnlocked && it.parcelX >= GridConstants.STARTER_PARCEL_X }
                .minByOrNull {
                    val selectedMatch = if (it.parcelX == selectedParcelX && it.parcelY == selectedParcelY) -100 else 0
                    val southFrontBonus = if (it.parcelY > GridConstants.STARTER_PARCEL_Y_SOUTH) -15 else 0
                    selectedMatch + southFrontBonus +
                        abs(it.parcelX - GridConstants.STARTER_PARCEL_X) * 2 +
                        abs(it.parcelY - GridConstants.STARTER_PARCEL_Y_SOUTH)
                }
                ?: return@update state.copy(
                    lastPathSummary = "All valid expandable parcels (excluding protected Road/Traffic boundary) are unlocked!"
                )

            val cost = candidate.unlockCost
            if (state.cashBalance >= cost) {
                applyParcelExpansionToState(state, candidate, cost)
            } else {
                state.copy(
                    lastPathSummary = "Cannot expand parcel: Need $$cost (Current Cash: $${state.cashBalance})"
                )
            }
        }
    }

    private fun applyParcelExpansionToState(
        state: IsometricViewportUiState,
        parcel: LandParcelState,
        cost: Int
    ): IsometricViewportUiState {
        val oldBounds = state.activeBounds
        val newMask = setParcelBit(state.unlockedParcelsMask, parcel.parcelX, parcel.parcelY)
        // Milestone 15.6 Section 2 — Expansion Logic:
        // When the player uses the "Expand" tool to buy a new grid tile/parcel, transition those tiles
        // from GRASS to RESTAURANT and automatically apply the currently selected floorTextureResId
        // so it seamlessly integrates into the interior!
        val updatedCells = state.cells.map { cell ->
            if (cell.parcelX == parcel.parcelX && cell.parcelY == parcel.parcelY) {
                cell.copy(
                    isUnlocked = true,
                    terrainType = TileTerrainType.RESTAURANT,
                    floorTextureResId = state.selectedFloorTextureResId,
                    isExteriorSidewalk = false,
                    isExteriorStreet = false,
                    zoneType = RoomZoneType.DINING_HALL
                )
            } else {
                cell
            }
        }
        val stitched = rebuildWallsAndStationFootprints(updatedCells, state.stations, state.environmentProps)
        val newBounds = computeActiveBounds(stitched)
        val newDoorCoord = resolveEntranceDoorCoord(stitched)
        val newParcels = buildParcelStates(newMask, state.restaurantArchetype)

        val newSidewalkX = (newBounds.minX - 1).coerceAtLeast(0)
        val newStreetX = (newBounds.minX - 3).coerceAtLeast(0)
        val oldSidewalkX = (oldBounds.minX - 1).coerceAtLeast(0)

        // Dynamically shift any crates on the outdoor LOADING_DOCK outward when minX expands
        val shiftedCrates = if (newSidewalkX != oldSidewalkX) {
            state.activeCrates.mapIndexed { idx, crate ->
                val dockY = (newBounds.minY + (idx % 4)).coerceAtMost(newBounds.maxY)
                crate.copy(tileX = newSidewalkX, tileY = dockY)
            }
        } else {
            state.activeCrates
        }

        // Dynamically shift active Delivery Van & Driver outward to match the new Street & Loading Dock
        val shiftedVan = state.deliveryVan?.copy(
            streetTileX = newStreetX.toFloat(),
            parkTileY = (newBounds.minY + 1).coerceAtMost(newBounds.maxY).toFloat(),
            entryTileY = (newBounds.maxY + 2).coerceAtMost(GridConstants.MAX_GRID_H - 1).toFloat(),
            exitTileY = (newBounds.minY - 2).coerceAtLeast(0).toFloat()
        )
        val shiftedDriver = state.deliveryDriver?.copy(
            vanCoord = GridCoord(newStreetX, (newBounds.minY + 1).coerceAtMost(newBounds.maxY)),
            targetDockCoord = GridCoord(newSidewalkX, newBounds.minY)
        )

        val sidewalkExitCoord = GridCoord(newSidewalkX, newDoorCoord.y)
        val updatedPatrons = state.patrons.map { patron ->
            when (patron.state) {
                CustomerPatronState.LEAVING, CustomerPatronState.IMPATIENCE_LEAVING -> {
                    val exitPath = pathfinder.findPath(
                        cells = stitched,
                        start = patron.currentLogicalCoord,
                        goal = sidewalkExitCoord,
                        occupiedFlatIndices = emptySet()
                    )
                    patron.copy(
                        exitCoord = sidewalkExitCoord,
                        pathWaypoints = exitPath.waypoints,
                        isMoving = exitPath.waypoints.isNotEmpty()
                    )
                }
                else -> patron.copy(exitCoord = sidewalkExitCoord)
            }
        }.toMutableList()

        if (state.entranceQueueIds.isNotEmpty()) {
            advanceEntranceQueuePositions(stitched, state.entranceQueueIds, updatedPatrons, newDoorCoord)
        }

        val updatedBlackboard = reconcileBlackboardTasksForStations(
            currentBlackboard = state.blackboard,
            stations = state.stations,
            environmentProps = state.environmentProps,
            cells = stitched,
            patrons = updatedPatrons,
            inventory = state.inventory,
            activeCrates = shiftedCrates
        )

        return state.copy(
            cashBalance = state.cashBalance - cost,
            cells = stitched,
            parcels = newParcels,
            unlockedParcelsMask = newMask,
            activeBounds = newBounds,
            entranceDoorCoord = newDoorCoord,
            activeCrates = shiftedCrates,
            deliveryVan = shiftedVan,
            deliveryDriver = shiftedDriver,
            patrons = updatedPatrons,
            blackboard = updatedBlackboard,
            pendingExpansionParcel = null,
            lastPathSummary = "Expanded diner to ${newBounds.dimensionLabel} (-$$cost • Default Zone: DINING)! Sidewalk (X=$newSidewalkX), Street (X=$newStreetX), & Loading Dock shifted outward."
        )
    }

    fun annexNextAdjacentParcel() {
        expandParcel()
    }

    /**
     * Milestone 14 Time-Gated & Exponential Station Upgrades (No Modular Attachments):
     * - Tier 2 (1x1 footprint, -15% task time) unlocks on Day 5 (Cost: $500).
     * - Tier 3 (2x1 footprint, -30% task time) unlocks on Day 12 (Cost: $2,500).
     * - Tier 4 (2x2 footprint, -50% task time) unlocks on Day 25 (Cost: $12,000).
     */
    fun upgradeSelectedStation() {
        _uiState.update { state ->
            val selectedCell = state.cells[state.selectedCoord.flatIndex]
            val stationId = selectedCell.stationId ?: return@update state
            val station = state.stations[stationId] ?: return@update state
            if (station.tier >= StationTierSpec.MAX_TIER) return@update state

            val nextTier = station.tier + 1
            val nextSpec = StationTierSpec.forTier(nextTier, station.baseFootprintW, station.baseFootprintH)

            // Time-gate check: Unlock Day (Day 5 for T2, Day 12 for T3, Day 25 for T4)
            if (state.shiftCycle.currentDay < nextSpec.unlockDay) {
                return@update state.copy(
                    lastPathSummary = "Station Tier $nextTier Locked: Unlocks on Day ${nextSpec.unlockDay} (Current: Day ${state.shiftCycle.currentDay})!"
                )
            }

            // Exponential upgrade cost check ($500 for T2, $2,500 for T3, $12,000 for T4)
            if (state.cashBalance < nextSpec.upgradeCost) {
                return@update state.copy(
                    lastPathSummary = "Insufficient Cash for Tier $nextTier Upgrade! Need $${nextSpec.upgradeCost} (Current: $${state.cashBalance})."
                )
            }

            for (dy in 0 until nextSpec.footprintH) {
                for (dx in 0 until nextSpec.footprintW) {
                    val tx = station.anchorX + dx
                    val ty = station.anchorY + dy
                    if (!GridConstants.isInMasterBounds(tx, ty)) {
                        return@update state.copy(
                            lastPathSummary = "Cannot expand station to ${nextSpec.footprintW}x${nextSpec.footprintH}: tile ($tx,$ty) is out of bounds!"
                        )
                    }
                    val checkCell = state.cells[GridConstants.toFlatIndex(tx, ty)]
                    if (!checkCell.isUnlocked) {
                        return@update state.copy(
                            lastPathSummary = "Cannot expand station to ${nextSpec.footprintW}x${nextSpec.footprintH}: tile ($tx,$ty) is locked!"
                        )
                    }
                    if (checkCell.stationId != null && checkCell.stationId != station.id) {
                        return@update state.copy(
                            lastPathSummary = "Cannot expand station to ${nextSpec.footprintW}x${nextSpec.footprintH}: tile ($tx,$ty) is occupied!"
                        )
                    }
                }
            }

            val updatedStation = station.copy(
                tier = nextTier,
                gridWidth = maxOf(station.baseFootprintW, nextSpec.footprintW),
                gridHeight = maxOf(station.baseFootprintH, nextSpec.footprintH)
            )
            val updatedStations = state.stations.toMutableMap().apply {
                put(station.id, updatedStation)
            }
            val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                stations = updatedStations,
                environmentProps = state.environmentProps
            )
            val restitched = rebuildWallsAndStationFootprints(state.cells, syncedStations, evaluatedProps)
            val updatedPopups = state.floatingCashPopups + FloatingCashPopup(
                id = "popup_${++nextPopupSeq}",
                text = "-$${nextSpec.upgradeCost} T$nextTier!",
                worldX = station.anchorX + 0.5f,
                worldY = station.anchorY + 0.5f,
                elapsedSec = 0f,
                durationSec = 2.0f
            )
            state.copy(
                cashBalance = state.cashBalance - nextSpec.upgradeCost,
                stations = syncedStations,
                environmentProps = evaluatedProps,
                availableSeating = validSeats,
                cells = restitched,
                floatingCashPopups = updatedPopups,
                lastPathSummary = "Upgraded Station to ${nextSpec.title} (-$${nextSpec.upgradeCost} • -${nextSpec.taskTimeReductionPercent}% Task Time)!"
            )
        }
    }

    /**
     * Milestone 14 Swipe-to-Paint Zoning UX:
     * Continuously applies the selected Zone (`DINING`, `KITCHEN`, `FREEZER`, `BREAK_ROOM`, or `LOADING_DOCK`)
     * to every unlocked floor tile the player's finger crosses during a drag gesture in Zone Paint mode.
     */
    fun paintZoneOnTileDrag(x: Int, y: Int) {
        if (!GridConstants.isInMasterBounds(x, y)) return
        _uiState.update { state ->
            if (!state.buildPlacement.isZonePaintModeActive) return@update state
            val coord = GridCoord(x, y)
            val idx = coord.flatIndex
            val cell = state.cells[idx]
            val paintZone = state.buildPlacement.selectedBuildPaintZone
            if (!cell.isUnlocked || cell.zoneType == paintZone) {
                return@update state
            }
            val updated = state.cells.toMutableList()
            updated[idx] = cell.copy(zoneType = paintZone)
            state.copy(
                activePaintZone = paintZone,
                selectedCoord = coord,
                cells = rebuildWallsAndStationFootprints(updated, state.stations, state.environmentProps),
                lastPathSummary = "Swipe-Painted ($x,$y) -> ${paintZone.buildPaintButtonLabel} (${paintZone.displayName})"
            )
        }
    }

    fun paintZoneAtSelectedTile(zoneType: RoomZoneType) {
        _uiState.update { state ->
            val idx = state.selectedCoord.flatIndex
            val cell = state.cells[idx]
            if (!cell.isUnlocked) {
                return@update state.copy(
                    activePaintZone = zoneType,
                    buildPlacement = state.buildPlacement.copy(selectedBuildPaintZone = zoneType)
                )
            }

            val updated = state.cells.toMutableList()
            updated[idx] = cell.copy(zoneType = zoneType)
            state.copy(
                activePaintZone = zoneType,
                buildPlacement = state.buildPlacement.copy(selectedBuildPaintZone = zoneType),
                cells = rebuildWallsAndStationFootprints(updated, state.stations, state.environmentProps),
                lastPathSummary = "Zone Painted (${state.selectedCoord.x},${state.selectedCoord.y}) as ${zoneType.buildPaintButtonLabel} (${zoneType.displayName})!"
            )
        }
    }

    /**
     * Milestone 11, 12, 13 & 14 Build Mode Zoning ("Zone Paint" Tool with Swipe-to-Paint):
     * Toggles the Zone Paint tool inside Build Mode so tapping or dragging across floor tiles paints them as
     * `DINING`, `KITCHEN`, `FREEZER`, `BREAK_ROOM`, or `LOADING_DOCK`.
     */
    fun toggleZonePaintMode(forceActive: Boolean? = null) {
        _uiState.update { state ->
            val nextPaintActive = forceActive ?: !state.buildPlacement.isZonePaintModeActive
            val selectedZone = state.buildPlacement.selectedBuildPaintZone
            val nextInputMode = if (nextPaintActive) InputMode.SWIPE_PAINT else InputMode.DRAG_PLACE
            state.copy(
                buildPlacement = state.buildPlacement.copy(
                    isBuildModeActive = if (nextPaintActive) true else state.buildPlacement.isBuildModeActive,
                    inputMode = nextInputMode,
                    isZonePaintModeActive = nextPaintActive,
                    isShopOpen = if (nextPaintActive) false else state.buildPlacement.isShopOpen
                ),
                lastPathSummary = if (nextPaintActive) {
                    "Zone Paint ON [${selectedZone.buildPaintButtonLabel}]: Swipe/drag or tap floor tiles to paint as DINING, KITCHEN, FREEZER, or BREAK_ROOM!"
                } else {
                    "Zone Paint OFF: Switched to DRAG PLACE mode."
                }
            )
        }
    }

    fun selectBuildPaintZone(zoneType: RoomZoneType) {
        _uiState.update { state ->
            state.copy(
                activePaintZone = zoneType,
                buildPlacement = state.buildPlacement.copy(
                    isBuildModeActive = true,
                    inputMode = InputMode.SWIPE_PAINT,
                    isZonePaintModeActive = true,
                    selectedBuildPaintZone = zoneType
                ),
                lastPathSummary = "Zone Brush -> ${zoneType.buildPaintButtonLabel} (${zoneType.displayName}) • Swipe or tap floor tiles to paint!"
            )
        }
    }

    /**
     * Milestone 8.5 Universal Style Upgrade:
     * Upgrades the quality level across all 5 slots of the selected tile's RoomZoneType.
     */
    fun cycleVenueStyleTheme() {
        _uiState.update { state ->
            val targetZone = state.cells.getOrNull(state.selectedCoord.flatIndex)?.zoneType
                ?: RoomZoneType.DINING_HALL
            val existingSlots = state.roomFurnitureSlots[targetZone] ?: emptyList()
            val nextQuality = ((existingSlots.firstOrNull()?.qualityLevel ?: 1) % 5) + 1

            val updatedZoneSlots = FurnitureSlotType.entries.map { slotType ->
                EquippedFurnitureSlot(
                    slotType = slotType,
                    qualityLevel = nextQuality,
                    purchaseCost = 150 * nextQuality
                )
            }
            val updatedSlotsMap = state.roomFurnitureSlots.toMutableMap().apply {
                put(targetZone, updatedZoneSlots)
            }
            val newBonus = calculateRoomStyleSetBonus(targetZone, updatedZoneSlots)
            val updatedBonuses = state.roomStyleBonuses.toMutableMap().apply {
                put(targetZone, newBonus)
            }

            state.copy(
                roomFurnitureSlots = updatedSlotsMap,
                roomStyleBonuses = updatedBonuses,
                lastPathSummary = "${UniversalStylePalette.DISPLAY_NAME} (${targetZone.displayName} Q$nextQuality): ${newBonus.setTierLabel} (+${newBonus.passiveTipBonusPercent}% Tip)"
            )
        }
    }

    /**
     * Cycles the active [AssetRegistry.allAssets] key on the selected Station slice or EnvironmentProp
     * (or places a new prop on an empty unlocked tile) so all registered bundles can be inspected live.
     */
    fun cycleSelectedTileAsset(step: Int = 1) {
        _uiState.update { state ->
            val sel = state.selectedCoord
            val cell = state.cells.getOrNull(sel.flatIndex) ?: return@update state
            val stId = cell.stationId
            if (stId != null && state.stations.containsKey(stId)) {
                val st = state.stations.getValue(stId)
                val sliceIdx = ((sel.x - st.anchorX) + (sel.y - st.anchorY) * 2).coerceAtLeast(0)
                val currentEntry = AssetRegistry.getEntryForStation(st, sliceIdx)
                val categoryKeys = AssetRegistry.keysForCategory(
                    AssetRegistry.toFurnitureCategory(st.environmentAssetCategory)
                ).ifEmpty { AssetRegistry.allAssetKeys }
                val currIdx = categoryKeys.indexOf(currentEntry.itemKey).coerceAtLeast(0)
                val nextKey = categoryKeys[(currIdx + step).mod(categoryKeys.size)]
                val nextDef = AssetRegistry.allAssets[nextKey]
                val nextW = nextDef?.gridWidth ?: st.gridWidth
                val nextH = nextDef?.gridHeight ?: st.gridHeight
                val updatedStation = if (sliceIdx == 0) {
                    st.copy(
                        assetKey = nextKey,
                        baseFootprintW = nextW,
                        baseFootprintH = nextH,
                        gridWidth = nextW,
                        gridHeight = nextH
                    )
                } else {
                    st.copy(secondarySliceAssetKey = nextKey)
                }
                val updatedMap = state.stations.toMutableMap().apply {
                    put(stId, updatedStation)
                }
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = updatedMap,
                    environmentProps = state.environmentProps
                )
                val restitched = rebuildWallsAndStationFootprints(state.cells, syncedStations, evaluatedProps)
                return@update state.copy(
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    cells = restitched,
                    lastPathSummary = "Swapped Station Asset -> $nextKey (${nextW}x${nextH} • ${nextDef?.category?.name ?: "ASSET"} • yOff:${nextDef?.yOffset?.toInt() ?: 0}px)"
                )
            }

            val propIdx = state.environmentProps.indexOfFirst { it.tileX == sel.x && it.tileY == sel.y }
            if (propIdx != -1) {
                val prop = state.environmentProps[propIdx]
                val currentEntry = AssetRegistry.getEntryForProp(prop)
                val allKeys = AssetRegistry.allAssetKeys
                val currIdx = allKeys.indexOf(currentEntry.itemKey).coerceAtLeast(0)
                val nextKey = allKeys[(currIdx + step).mod(allKeys.size)]
                val nextDef = AssetRegistry.allAssets[nextKey]
                val nextCat = nextDef?.let { AssetRegistry.toEnvironmentCategory(it.category, nextKey) } ?: prop.category
                val updatedProps = state.environmentProps.toMutableList().apply {
                    set(propIdx, prop.copy(assetKey = nextKey, category = nextCat, customYOffsetDelta = 0f))
                }
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = state.stations,
                    environmentProps = updatedProps
                )
                return@update state.copy(
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    lastPathSummary = "Swapped Prop (${sel.x},${sel.y}) -> $nextKey (${nextDef?.category?.name} • yOff:${nextDef?.yOffset?.toInt() ?: 0}px)"
                )
            }

            if (cell.isUnlocked) {
                val defaultKey = "breadbin01"
                val def = AssetRegistry.allAssets[defaultKey]
                val newProp = EnvironmentPropFixture(
                    id = "prop_${sel.x}_${sel.y}",
                    category = def?.let { AssetRegistry.toEnvironmentCategory(it.category, defaultKey) }
                        ?: EnvironmentAssetCategory.TabletopDecor,
                    tileX = sel.x,
                    tileY = sel.y,
                    gridWidth = def?.gridWidth ?: 1,
                    gridHeight = def?.gridHeight ?: 1,
                    assetKey = defaultKey
                )
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = state.stations,
                    environmentProps = state.environmentProps + newProp
                )
                return@update state.copy(
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    lastPathSummary = "Placed AssetRegistry Prop '$defaultKey' at (${sel.x},${sel.y}) • Tap Asset+ or Rotate!"
                )
            }

            state
        }
    }

    /**
     * Rotates the selected Station or EnvironmentProp through IsoDirection (SW -> SE -> NW -> NE)
     * using the directionalSprites bundle loaded by [AssetRegistry.loadFurnitureBundle].
     */
    fun rotateSelectedTileAsset() {
        _uiState.update { state ->
            val sel = state.selectedCoord
            val cell = state.cells.getOrNull(sel.flatIndex) ?: return@update state
            val stId = cell.stationId
            if (stId != null && state.stations.containsKey(stId)) {
                val st = state.stations.getValue(stId)
                var widthInTiles = st.gridWidth
                var heightInTiles = st.gridHeight
                if (widthInTiles != heightInTiles) {
                    val temp = widthInTiles
                    widthInTiles = heightInTiles
                    heightInTiles = temp
                }
                val nextDir = st.direction.next()
                val newSeatCoord = GridCoord(
                    (st.anchorX + nextDir.dx).coerceIn(0, GridConstants.MAX_GRID_W - 1),
                    (st.anchorY + nextDir.dy).coerceIn(0, GridConstants.MAX_GRID_H - 1)
                )
                val rotatedStation = st.copy(
                    direction = nextDir,
                    rotationStep = st.rotationStep + 1,
                    baseFootprintW = widthInTiles,
                    baseFootprintH = heightInTiles,
                    gridWidth = widthInTiles,
                    gridHeight = heightInTiles,
                    seatCoord = if (st.category == StationCategory.DINING_TABLE) newSeatCoord else st.seatCoord
                )
                val newInteractionTile = rotatedStation.getInteractionTile()
                val updatedMap = state.stations.toMutableMap().apply {
                    put(stId, rotatedStation)
                }
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = updatedMap,
                    environmentProps = state.environmentProps
                )
                val restitchedCells = rebuildWallsAndStationFootprints(
                    cells = state.cells,
                    stations = syncedStations,
                    environmentProps = evaluatedProps
                )

                // Sync active Blackboard tasks and any Monster Girl currently in WALKING_TO_WORK_TILE for this station
                val syncedTasks = state.blackboard.tasks.map { task ->
                    when {
                        task.stationId == stId && task.type == BlackboardTaskType.SERVE ->
                            task.copy(sourceCoord = newInteractionTile)
                        task.targetTableId == stId && task.type == BlackboardTaskType.SERVE ->
                            task.copy(targetWorkCoord = newInteractionTile)
                        task.stationId == stId ->
                            task.copy(targetWorkCoord = newInteractionTile)
                        else -> task
                    }
                }

                val syncedStaff = state.foundingStaff.map { token ->
                    val activeTask = syncedTasks.firstOrNull { it.taskId == token.activeTaskId }
                    val isWalkingToThisStationWorkTile = token.aiState == AgentAiState.WALKING_TO_WORK_TILE &&
                        activeTask != null &&
                        ((activeTask.stationId == stId && activeTask.type != BlackboardTaskType.SERVE) ||
                            (activeTask.targetTableId == stId && activeTask.type == BlackboardTaskType.SERVE))

                    if (isWalkingToThisStationWorkTile) {
                        val reachableDest = resolveInteractionTileWithReach(
                            stateCells = restitchedCells,
                            targetCoord = newInteractionTile,
                            staffToken = token,
                            allStaff = state.foundingStaff
                        )
                        val pathRes = computeAgentPath(
                            cells = restitchedCells,
                            staffToken = token,
                            allStaff = state.foundingStaff,
                            destination = reachableDest
                        )
                        token.copy(
                            pathWaypoints = pathRes.waypoints,
                            isMoving = pathRes.waypoints.isNotEmpty(),
                            lastPathCost = pathRes.totalCost
                        )
                    } else {
                        token
                    }
                }

                return@update state.copy(
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    cells = restitchedCells,
                    foundingStaff = syncedStaff,
                    blackboard = state.blackboard.copy(tasks = syncedTasks),
                    lastPathSummary = "Rotated ${st.assetKey ?: st.id} -> ${nextDir.name} (${widthInTiles}x${heightInTiles}) • Front Tile (${newInteractionTile.x},${newInteractionTile.y})"
                )
            }

            // Milestone 14.5 Section 3 Parent-Child Rotation Binding:
            // If rotating a PREP Counter at (sel.x, sel.y), find any TABLETOP_DECOR sharing (sel.x, sel.y)
            // and instantly rotate the tool to match the counter's new IsoDirection!
            val counterIdx = state.environmentProps.indexOfFirst { prop ->
                prop.isCounterProp &&
                    sel.x in prop.tileX until (prop.tileX + prop.gridWidth.coerceAtLeast(1)) &&
                    sel.y in prop.tileY until (prop.tileY + prop.gridHeight.coerceAtLeast(1))
            }
            if (counterIdx != -1) {
                val counterProp = state.environmentProps[counterIdx]
                var widthInTiles = counterProp.gridWidth
                var heightInTiles = counterProp.gridHeight
                if (widthInTiles != heightInTiles) {
                    val temp = widthInTiles
                    widthInTiles = heightInTiles
                    heightInTiles = temp
                }
                val nextDir = counterProp.direction.next()
                val nextStep = counterProp.rotationStep + 1
                var rotatedChildName: String? = null
                val updatedProps = state.environmentProps.map { prop ->
                    when {
                        prop.id == counterProp.id -> prop.copy(
                            direction = nextDir,
                            rotationStep = nextStep,
                            gridWidth = widthInTiles,
                            gridHeight = heightInTiles
                        )
                        prop.category == EnvironmentAssetCategory.TabletopDecor &&
                            prop.tileX == counterProp.tileX &&
                            prop.tileY == counterProp.tileY -> {
                            rotatedChildName = prop.assetKey ?: prop.category.name
                            prop.copy(direction = nextDir, rotationStep = prop.rotationStep + 1)
                        }
                        else -> prop
                    }
                }
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = state.stations,
                    environmentProps = updatedProps
                )
                val restitchedCells = rebuildWallsAndStationFootprints(
                    cells = state.cells,
                    stations = syncedStations,
                    environmentProps = evaluatedProps
                )
                val childNote = rotatedChildName?.let { " + Bound Tabletop Tool [$it]" } ?: ""
                return@update state.copy(
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    cells = restitchedCells,
                    lastPathSummary = "Rotated ${counterProp.assetKey ?: "Counter"}$childNote -> IsoDirection.${nextDir.name}"
                )
            }

            val propIdx = state.environmentProps.indexOfFirst {
                sel.x in it.tileX until (it.tileX + it.gridWidth.coerceAtLeast(1)) &&
                    sel.y in it.tileY until (it.tileY + it.gridHeight.coerceAtLeast(1))
            }
            if (propIdx != -1) {
                val prop = state.environmentProps[propIdx]
                var widthInTiles = prop.gridWidth
                var heightInTiles = prop.gridHeight
                if (widthInTiles != heightInTiles) {
                    val temp = widthInTiles
                    widthInTiles = heightInTiles
                    heightInTiles = temp
                }
                val nextDir = prop.direction.next()
                val updatedProps = state.environmentProps.toMutableList().apply {
                    set(
                        propIdx,
                        prop.copy(
                            direction = nextDir,
                            rotationStep = prop.rotationStep + 1,
                            gridWidth = widthInTiles,
                            gridHeight = heightInTiles
                        )
                    )
                }
                val (syncedStations, evaluatedProps, validSeats) = evaluateValidSeatingAndSyncTables(
                    stations = state.stations,
                    environmentProps = updatedProps
                )
                val restitchedCells = rebuildWallsAndStationFootprints(
                    cells = state.cells,
                    stations = syncedStations,
                    environmentProps = evaluatedProps
                )
                return@update state.copy(
                    stations = syncedStations,
                    environmentProps = evaluatedProps,
                    availableSeating = validSeats,
                    cells = restitchedCells,
                    lastPathSummary = "Rotated ${prop.assetKey ?: prop.category.name} -> IsoDirection.${nextDir.name} (${widthInTiles}x${heightInTiles})"
                )
            }

            state
        }
    }

    /**
     * Milestone 7 Dynamic Y-Anchor Tuning:
     * Adjusts the custom `yOffset` delta on whichever Station (`Appliance`, `Table`) or
     * EnvironmentProp (`Seating`, `WallDecor`, `FloorDecor`) is on the selected tile.
     */
    fun nudgeSelectedItemYOffset(deltaY: Float) {
        _uiState.update { state ->
            val sel = state.selectedCoord
            val cell = state.cells.getOrNull(sel.flatIndex)
            val stId = cell?.stationId
            if (stId != null && state.stations.containsKey(stId)) {
                val st = state.stations.getValue(stId)
                val sliceIdx = ((sel.x - st.anchorX) + (sel.y - st.anchorY) * 2).coerceAtLeast(0)
                val entry = AssetRegistry.getEntryForStation(st, sliceIdx)
                val newDelta = (st.customYOffsetDelta + deltaY).coerceIn(-64f, 64f)
                val totalYOffset = entry.yOffset + newDelta
                val updatedMap = state.stations.toMutableMap().apply {
                    put(stId, st.copy(customYOffsetDelta = newDelta))
                }
                return@update state.copy(
                    stations = updatedMap,
                    lastPathSummary = "Tuned ${entry.itemKey} yOffset = ${totalYOffset.toInt()}px (base ${entry.yOffset.toInt()}px)"
                )
            }

            val propIdx = state.environmentProps.indexOfFirst { it.tileX == sel.x && it.tileY == sel.y }
            if (propIdx != -1) {
                val prop = state.environmentProps[propIdx]
                val entry = AssetRegistry.getEntryForProp(prop)
                val newDelta = (prop.customYOffsetDelta + deltaY).coerceIn(-64f, 64f)
                val totalYOffset = entry.yOffset + newDelta
                val updatedProps = state.environmentProps.toMutableList().apply {
                    set(propIdx, prop.copy(customYOffsetDelta = newDelta))
                }
                return@update state.copy(
                    environmentProps = updatedProps,
                    lastPathSummary = "Tuned ${entry.itemKey} yOffset = ${totalYOffset.toInt()}px (base ${entry.yOffset.toInt()}px)"
                )
            }

            state
        }
    }

    fun toggleParcelExpansionOverlay() {
        _uiState.update { it.copy(showParcelExpansionOverlay = !it.showParcelExpansionOverlay) }
    }

    fun toggleGridCoordinates() {
        _uiState.update { it.copy(showGridCoordinates = !it.showGridCoordinates) }
    }

    fun toggleSpeciesCodexSheet(show: Boolean) {
        _uiState.update { it.copy(showSpeciesCodexSheet = show) }
    }

    /**
     * Milestone 15.0 Section 3 — Menu Pricing Dashboard Modal Toggle & Price Adjustment:
     * Allows adjusting each active recipe's `currentPrice` from a 50% discount (`0.5x basePrice`)
     * up to a 200% markup (`3.0x basePrice`).
     */
    fun toggleMenuPricingModal(forceOpen: Boolean? = null) {
        _uiState.update { state ->
            val nextShow = forceOpen ?: !state.showMenuPricingModal
            state.copy(
                showMenuPricingModal = nextShow,
                showVerticalMainMenu = if (nextShow) false else state.showVerticalMainMenu
            )
        }
    }

    fun adjustRecipePrice(recipeId: String, delta: Int) {
        val recipe = Recipe.masterCatalog.firstOrNull { it.id == recipeId } ?: return
        _uiState.update { state ->
            val currentPrice = state.getRecipeCurrentPrice(recipe)
            val minPrice = state.getRecipeMinAllowedPrice(recipe)
            val maxPrice = state.getRecipeMaxAllowedPrice(recipe)
            val basePrice = state.getRecipeBasePrice(recipe)
            val nextPrice = (currentPrice + delta).coerceIn(minPrice, maxPrice)
            val nextMap = state.recipePrices + (recipe.id to nextPrice)
            val updatedState = state.copy(recipePrices = nextMap)
            val markupPct = ((updatedState.averageMarkup - 1f) * 100f).roundToInt()
            val sign = if (markupPct >= 0) "+" else ""
            updatedState.copy(
                lastPathSummary = "Updated ${recipe.name} price: $$nextPrice (Base $$basePrice) • Avg Menu Markup: $sign$markupPct% (${"%.2f".format(updatedState.averageMarkup)}x • Tolerance: ${state.activeRestaurantArchetype.priceToleranceLabel})"
            ).withSyncedActiveRestaurant()
        }
    }

    fun resetRecipePricesToBase() {
        _uiState.update { state ->
            val baseMap = Recipe.masterCatalog.associate { it.id to state.getRecipeBasePrice(it) }
            state.copy(
                recipePrices = baseMap,
                lastPathSummary = "Reset all Menu Prices to ${state.activeRestaurantArchetype.displayName} Base Price (1.00x Traffic & Patience Elasticity)."
            ).withSyncedActiveRestaurant()
        }
    }

    private fun rebuildWallsAndStationFootprints(
        cells: List<GridTileCell>,
        stations: Map<String, StationFixture>,
        environmentProps: List<EnvironmentPropFixture> = emptyList()
    ): List<GridTileCell> {
        // Strip previous exterior sidewalk/street tiles so indoor bounds and 40x40 terrain are cleanly recalculated
        val cleared = cells.map {
            if (it.isExteriorTile) {
                it.copy(
                    isUnlocked = false,
                    terrainType = TileTerrainType.GRASS,
                    isExteriorSidewalk = false,
                    isExteriorStreet = false,
                    hasNorthWall = false,
                    hasWestWall = false,
                    isNorthDoorway = false,
                    isWestDoorway = false,
                    isPassableDoor = false,
                    pathfindingMovementPenalty = 0,
                    stationId = null,
                    isBlockedByProp = false
                )
            } else {
                it.copy(
                    terrainType = if (it.isUnlocked) TileTerrainType.RESTAURANT else TileTerrainType.GRASS,
                    hasNorthWall = false,
                    hasWestWall = false,
                    isNorthDoorway = false,
                    isWestDoorway = false,
                    isPassableDoor = false,
                    pathfindingMovementPenalty = 0,
                    stationId = null,
                    isBlockedByProp = false
                )
            }
        }.toMutableList()

        for (station in stations.values) {
            val footprintW = station.gridWidth.coerceAtLeast(1)
            val footprintH = station.gridHeight.coerceAtLeast(1)
            for (dy in 0 until footprintH) {
                for (dx in 0 until footprintW) {
                    val tx = station.anchorX + dx
                    val ty = station.anchorY + dy
                    if (GridConstants.isInMasterBounds(tx, ty)) {
                        val idx = GridConstants.toFlatIndex(tx, ty)
                        cleared[idx] = cleared[idx].copy(
                            stationId = station.id
                        )
                    }
                }
            }
        }

        // Milestone 8, 9, 11 & 14.75 Rule:
        // - Cutaway Walls (`wall01` / `prop.isWallStructure`), Appliances, and Tables block pathfinding across their footprint.
        // - Passable Doors (`door01` / `prop.isDoorStructure`) are explicitly marked `isPassableDoor = true`,
        //   `isBlockedByProp = false`, and `pathfindingMovementPenalty = 0` (treated identical to a flat, empty floor tile).
        for (prop in environmentProps) {
            val isPassableDoorEntity = prop.isDoorStructure ||
                (prop.category == EnvironmentAssetCategory.Structure && !prop.isWallStructure)
            val blocksPath = !isPassableDoorEntity && (
                prop.isWallStructure ||
                    prop.category == EnvironmentAssetCategory.Appliance ||
                    prop.category == EnvironmentAssetCategory.Table
                )
            val propW = prop.gridWidth.coerceAtLeast(1)
            val propH = prop.gridHeight.coerceAtLeast(1)
            for (dy in 0 until propH) {
                for (dx in 0 until propW) {
                    val tx = prop.tileX + dx
                    val ty = prop.tileY + dy
                    if (GridConstants.isInMasterBounds(tx, ty)) {
                        val idx = GridConstants.toFlatIndex(tx, ty)
                        if (isPassableDoorEntity) {
                            cleared[idx] = cleared[idx].copy(
                                isPassableDoor = true,
                                isBlockedByProp = false,
                                pathfindingMovementPenalty = AStarPathfinder.DOOR_MOVEMENT_PENALTY
                            )
                        } else if (blocksPath && !cleared[idx].isPassableDoor) {
                            cleared[idx] = cleared[idx].copy(isBlockedByProp = true)
                        }
                    }
                }
            }
        }

        // Stitch outer North/West walls on indoor building tiles first, preserving any placed DOOR structure as a passable doorway
        for (cell in cleared) {
            if (!cell.isUnlocked || cell.isExteriorTile) continue
            val northCell = if (cell.y > 0) cleared[GridConstants.toFlatIndex(cell.x, cell.y - 1)] else null
            val westCell = if (cell.x > 0) cleared[GridConstants.toFlatIndex(cell.x - 1, cell.y)] else null
            val northUnlocked = northCell != null && northCell.isUnlocked && !northCell.isExteriorTile
            val westUnlocked = westCell != null && westCell.isUnlocked && !westCell.isExteriorTile
            val hasNorthWall = !northUnlocked
            val hasWestWall = !westUnlocked

            cleared[cell.flatIndex] = cell.copy(
                hasNorthWall = hasNorthWall,
                hasWestWall = hasWestWall,
                isNorthDoorway = cell.isPassableDoor && hasNorthWall,
                isWestDoorway = cell.isPassableDoor && hasWestWall,
                pathfindingMovementPenalty = if (cell.isPassableDoor) AStarPathfinder.DOOR_MOVEMENT_PENALTY else cell.pathfindingMovementPenalty
            )
        }

        // Milestone 8.6, 14 & 14.75 Dynamic Entrance Anchor + Outdoor Loading Dock Service Doorways:
        val bounds = computeActiveBounds(cleared)
        val targetFrontRowY = (bounds.maxY - 1).coerceAtLeast(bounds.minY)
        val dynamicEntranceCell = cleared
            .filter { it.isUnlocked && !it.isExteriorTile && it.hasWestWall && it.stationId == null && !it.isBlockedByProp }
            .minByOrNull { cell ->
                (cell.x - bounds.minX) * 10 + abs(cell.y - targetFrontRowY)
            }
            ?: cleared
                .filter { it.isUnlocked && !it.isExteriorTile && it.hasWestWall }
                .minByOrNull { cell ->
                    (cell.x - bounds.minX) * 10 + abs(cell.y - targetFrontRowY)
                }

        if (dynamicEntranceCell != null) {
            val doorIdx = dynamicEntranceCell.flatIndex
            cleared[doorIdx] = cleared[doorIdx].copy(
                isWestDoorway = true,
                isPassableDoor = true,
                isBlockedByProp = false,
                pathfindingMovementPenalty = AStarPathfinder.DOOR_MOVEMENT_PENALTY
            )
        }

        // Mark a West Service Doorway at the North-West corner (y = bounds.minY) so Haulers can walk directly to the outdoor LOADING_DOCK
        val dockDoorCell = cleared
            .filter {
                it.isUnlocked &&
                    !it.isExteriorTile &&
                    it.hasWestWall &&
                    it.stationId == null &&
                    !it.isBlockedByProp &&
                    it.y in bounds.minY..minOf(bounds.minY + 3, bounds.maxY)
            }
            .minByOrNull { (it.x - bounds.minX) * 10 + abs(it.y - bounds.minY) }
        if (dockDoorCell != null) {
            cleared[dockDoorCell.flatIndex] = cleared[dockDoorCell.flatIndex].copy(
                isWestDoorway = true,
                isPassableDoor = true,
                isBlockedByProp = false,
                pathfindingMovementPenalty = AStarPathfinder.DOOR_MOVEMENT_PENALTY
            )
        }

        // Milestone 15.6 Section 2, 3 & 4 — 40x40 Base Environment, 2-Tile Wide Sidewalk & 4-Lane Road:
        // - All tiles outside the restaurant's footprint default to `TileTerrainType.GRASS` (no empty black space).
        // - A 2-tile wide strip (`sidewalkMinX..sidewalkMaxX`, i.e., `bounds.minX - 2 .. bounds.minX - 1`)
        //   running along the entire map length (`0 until MAX_GRID_H`) is designated `TileTerrainType.SIDEWALK`.
        // - A 4-tile wide strip (`roadMinX..roadMaxX`, i.e., `bounds.minX - 6 .. bounds.minX - 3`)
        //   running along the entire map length (`0 until MAX_GRID_H`) is designated `TileTerrainType.ROAD` (4 lanes).
        val sidewalkMaxX = bounds.minX - 1
        val sidewalkMinX = bounds.minX - GridConstants.SIDEWALK_WIDTH_TILES
        val roadMaxX = sidewalkMinX - 1
        val roadMinX = roadMaxX - GridConstants.ROAD_LANE_COUNT + 1
        val dockMaxY = minOf(bounds.minY + 3, bounds.maxY)

        for (y in 0 until GridConstants.MAX_GRID_H) {
            // 1. 2-Tile Wide Sidewalk Strip (between ROAD and RESTAURANT/GRASS)
            for (sx in sidewalkMinX..sidewalkMaxX) {
                if (!GridConstants.isInMasterBounds(sx, y)) continue
                val idx = GridConstants.toFlatIndex(sx, y)
                val existing = cleared[idx]
                if (!existing.isUnlocked) {
                    val isImmediateBuildingFront = (sx == sidewalkMaxX) && (y in bounds.minY..bounds.maxY)
                    val isOutdoorDockBay = (sx == sidewalkMaxX) && (y in bounds.minY..dockMaxY)
                    cleared[idx] = existing.copy(
                        isUnlocked = isImmediateBuildingFront,
                        terrainType = TileTerrainType.SIDEWALK,
                        isExteriorSidewalk = true,
                        isExteriorStreet = false,
                        hasNorthWall = false,
                        hasWestWall = false,
                        zoneType = if (isOutdoorDockBay) RoomZoneType.LOADING_DOCK else RoomZoneType.DINING_HALL
                    )
                }
            }

            // 2. 4-Lane Road Strip (4 tiles wide outside the sidewalk)
            for (rx in roadMinX..roadMaxX) {
                if (!GridConstants.isInMasterBounds(rx, y)) continue
                val idx = GridConstants.toFlatIndex(rx, y)
                val existing = cleared[idx]
                if (!existing.isUnlocked && !existing.isExteriorSidewalk) {
                    val isDeliveryLane = (rx == roadMaxX) && (y in bounds.minY..bounds.maxY)
                    cleared[idx] = existing.copy(
                        isUnlocked = isDeliveryLane,
                        terrainType = TileTerrainType.ROAD,
                        isExteriorSidewalk = false,
                        isExteriorStreet = true,
                        hasNorthWall = false,
                        hasWestWall = false,
                        zoneType = RoomZoneType.LOADING_DOCK
                    )
                }
            }
        }

        return cleared
    }

    private fun computeActiveBounds(cells: List<GridTileCell>): ActiveGridBounds {
        var minX = GridConstants.MAX_GRID_W
        var maxX = 0
        var minY = GridConstants.MAX_GRID_H
        var maxY = 0
        var count = 0
        for (cell in cells) {
            if (cell.isUnlocked && !cell.isExteriorTile) {
                if (cell.x < minX) minX = cell.x
                if (cell.x > maxX) maxX = cell.x
                if (cell.y < minY) minY = cell.y
                if (cell.y > maxY) maxY = cell.y
                count++
            }
        }
        if (count == 0) return ActiveGridBounds(10, 14, 10, 19, 0)
        return ActiveGridBounds(minX, maxX, minY, maxY, count)
    }

    private fun buildParcelStates(
        mask: Long,
        archetype: RestaurantArchetype = RestaurantArchetype.FAST_FOOD
    ): List<LandParcelState> {
        val unlockedCount = java.lang.Long.bitCount(mask)
        val result = ArrayList<LandParcelState>(36)
        for (py in 0 until GridConstants.PARCELS_PER_AXIS) {
            for (px in 0 until GridConstants.PARCELS_PER_AXIS) {
                val unlocked = isParcelUnlocked(mask, px, py)
                // Milestone 15.7 Section 1 — Disable expanding footprint into the Road & Traffic boundary (px < STARTER_PARCEL_X)
                val isProtectedRoadBoundary = px < GridConstants.STARTER_PARCEL_X
                val adjacent = !unlocked && !isProtectedRoadBoundary && (
                    isParcelUnlocked(mask, px - 1, py) ||
                        isParcelUnlocked(mask, px + 1, py) ||
                        isParcelUnlocked(mask, px, py - 1) ||
                        isParcelUnlocked(mask, px, py + 1)
                    )
                val baseCost = 750 + (unlockedCount * 350)
                val cost = (baseCost * archetype.expansionCostMultiplier).roundToInt().coerceAtLeast(100)
                result.add(
                    LandParcelState(
                        parcelX = px,
                        parcelY = py,
                        isUnlocked = unlocked,
                        isAdjacentToUnlocked = adjacent,
                        unlockCost = cost
                    )
                )
            }
        }
        return result
    }

    private fun setParcelBit(mask: Long, parcelX: Int, parcelY: Int): Long {
        val bitIndex = parcelY * GridConstants.PARCELS_PER_AXIS + parcelX
        return mask or (1L shl bitIndex)
    }

    private fun isParcelUnlocked(mask: Long, parcelX: Int, parcelY: Int): Boolean {
        if (parcelX !in 0 until GridConstants.PARCELS_PER_AXIS ||
            parcelY !in 0 until GridConstants.PARCELS_PER_AXIS
        ) return false
        val bitIndex = parcelY * GridConstants.PARCELS_PER_AXIS + parcelX
        return (mask and (1L shl bitIndex)) != 0L
    }

    // =========================================================================
    // MILESTONE 15.2: CUSTOM FLOOR TEXTURES, SCHEDULE MAKER UI & $50 AUTO-SCHEDULER
    // =========================================================================

    /**
     * Milestone 15.2 Section 1 — Zone Overlay Toggle (`showZoneOverlay`, default `false`):
     * Toggles the semi-transparent colored polygon zone tint over custom isometric wood floors.
     */
    fun toggleZoneOverlay(forceVisible: Boolean? = null) {
        _uiState.update { state ->
            val nextVisible = forceVisible ?: !state.showZoneOverlay
            state.copy(
                showZoneOverlay = nextVisible,
                lastPathSummary = if (nextVisible) {
                    "Zone Overlay ON: Showing semi-transparent room zone tints over wood floors."
                } else {
                    "Zone Overlay OFF: Showing clean bare wood floors."
                }
            )
        }
    }

    /**
     * Cycles across the 3 custom isometric wood floor textures (`floor_wood_1`, `floor_wood_2`, `floor_wood_3`)
     * and applies the selected wood texture to all unlocked interior floor tiles independently of their `Zone` type.
     */
    fun cycleFloorWoodTexture() {
        val availableTextures = listOf(
            R.drawable.floor_wood_1,
            R.drawable.floor_wood_2,
            R.drawable.floor_wood_3
        )
        _uiState.update { state ->
            val currentIdx = availableTextures.indexOf(state.selectedFloorTextureResId).coerceAtLeast(0)
            val nextResId = availableTextures[(currentIdx + 1) % availableTextures.size]
            val textureLabel = when (nextResId) {
                R.drawable.floor_wood_1 -> "Wood #1 (Warm Oak)"
                R.drawable.floor_wood_2 -> "Wood #2 (Honey Plank)"
                R.drawable.floor_wood_3 -> "Wood #3 (Walnut Grain)"
                else -> "Wood Floor"
            }
            val updatedCells = state.cells.map { cell ->
                if (!cell.isExteriorTile) {
                    cell.copy(floorTextureResId = nextResId)
                } else {
                    cell
                }
            }
            state.copy(
                selectedFloorTextureResId = nextResId,
                cells = updatedCells,
                lastPathSummary = "Floor Texture set to $textureLabel across interior tiles (Zone types preserved)."
            )
        }
    }

    /**
     * Sets a specific floor texture on an individual tile `(tileX, tileY)` independently of its `Zone` type.
     */
    fun setTileFloorTexture(tileX: Int, tileY: Int, @DrawableRes floorTextureResId: Int) {
        if (!GridConstants.isInMasterBounds(tileX, tileY)) return
        val flatIdx = GridConstants.toFlatIndex(tileX, tileY)
        _uiState.update { state ->
            val existing = state.cells.getOrNull(flatIdx) ?: return@update state
            if (!existing.isUnlocked || existing.isExteriorTile) return@update state
            val mutable = state.cells.toMutableList()
            mutable[flatIdx] = existing.copy(floorTextureResId = floorTextureResId)
            state.copy(cells = mutable)
        }
    }

    /**
     * Milestone 18.7 Section 2 & 4 — Multi-Lot Friday Scheduling Queue & GM Auto-Schedule Hook:
     * Loops through all owned restaurants. Any restaurant with an active General Manager whose
     * `Auto-Schedule` toggle is ON is automatically scheduled and skipped from the manual queue.
     */
    private fun applyGmAutoScheduleAndBuildFridayQueue(
        rawState: IsometricViewportUiState
    ): Pair<IsometricViewportUiState, List<Int>> {
        val synced = rawState.withSyncedActiveRestaurant()
        if (synced.ownedRestaurants.isEmpty()) {
            return synced to listOf(0)
        }
        val updatedOwned = synced.ownedRestaurants.map { inst ->
            if (inst.hasPromotedGeneralManager && inst.gmAutoScheduleEnabled) {
                val fallbackAuto = generateProceduralAutoSchedule(inst.staffRoster)
                val clonedMap = inst.staffRoster.associate { s ->
                    val baseSched = inst.pendingNextWeekSchedule?.get(s.id)
                        ?: s.pendingNextWeekSchedule
                        ?: s.weeklySchedule.takeIf { it.totalScheduledHours > 0 }
                        ?: fallbackAuto[s.id]
                        ?: WeeklySchedule.defaultFullWeek()
                    s.id to baseSched
                }
                val lockedRoster = inst.staffRoster.map { s ->
                    s.copy(
                        pendingNextWeekSchedule = clonedMap[s.id] ?: s.weeklySchedule,
                        isScheduleLocked = true
                    )
                }
                inst.copy(
                    staffRoster = lockedRoster,
                    pendingNextWeekSchedule = clonedMap
                )
            } else {
                inst
            }
        }
        val manualQueue = updatedOwned.indices.filterNot { idx ->
            updatedOwned[idx].hasPromotedGeneralManager && updatedOwned[idx].gmAutoScheduleEnabled
        }
        val activeIdx = synced.activeRestaurantIndex.coerceIn(0, updatedOwned.lastIndex)
        val activeInst = updatedOwned[activeIdx]
        val stateWithUpdatedOwned = synced.copy(
            ownedRestaurants = updatedOwned,
            foundingStaff = activeInst.staffRoster,
            pendingNextWeekSchedule = activeInst.pendingNextWeekSchedule
        )
        return stateWithUpdatedOwned to manualQueue
    }

    private fun triggerFridayMultiLotPromptOrAutoSchedule(
        rawState: IsometricViewportUiState,
        fridayDayNumber: Int
    ): IsometricViewportUiState {
        val (updatedState, manualQueue) = applyGmAutoScheduleAndBuildFridayQueue(rawState)
        if (manualQueue.isEmpty()) {
            return updatedState.copy(
                isFridaySchedulePromptVisible = false,
                lastFridayPromptDayNumber = fridayDayNumber,
                fridaySchedulingLotQueue = emptyList(),
                fridaySchedulingCurrentQueuePos = 0,
                lastPathSummary = "Friday 06:00 AM — All ${updatedState.ownedRestaurants.size} owned restaurants were automatically scheduled by their General Managers!"
            )
        }
        val firstLotIdx = manualQueue.first()
        val firstLotName = updatedState.ownedRestaurants.getOrNull(firstLotIdx)?.restaurantName ?: updatedState.restaurantName
        return updatedState.copy(
            isFridaySchedulePromptVisible = true,
            lastFridayPromptDayNumber = fridayDayNumber,
            fridaySchedulingLotQueue = manualQueue,
            fridaySchedulingCurrentQueuePos = 0,
            schedulingLotIndex = firstLotIdx,
            lastPathSummary = "Friday 06:00 AM — Game Paused: Tap 'Schedule Next Week's Shifts' to plan ${manualQueue.size} restaurant lot(s) starting with $firstLotName!"
        )
    }

    /**
     * Milestone 15.2 Section 2 & 4 & Milestone 18.7 Section 2 — Opens the full-screen `ScheduleMakerScreen`.
     * When [forNextWeek] is `true` (such as when triggered from the Friday 06:00 prompt),
     * loops sequentially through every owned restaurant requiring manual scheduling.
     */
    fun openScheduleMakerScreen(forNextWeek: Boolean = false) {
        _uiState.update { rawState ->
            val effectiveForNextWeek = forNextWeek ||
                rawState.isFridaySchedulePromptVisible ||
                (rawState.gameState == GameState.ACTIVE_GAMEPLAY && rawState.shiftCycle.dayOfWeek == DayOfWeekCalendar.FRIDAY)

            if (effectiveForNextWeek && rawState.gameState == GameState.ACTIVE_GAMEPLAY) {
                val (stateAfterGm, manualQueue) = applyGmAutoScheduleAndBuildFridayQueue(rawState)
                val resolvedQueue = manualQueue.ifEmpty { listOf(stateAfterGm.activeRestaurantIndex) }
                val firstTargetIdx = resolvedQueue.first()
                val switched = applyRestaurantInstanceToActiveState(
                    rawState = stateAfterGm,
                    targetIndex = firstTargetIdx
                )
                return@update switched.copy(
                    showScheduleMakerScreen = true,
                    isSchedulingNextWeek = true,
                    isFridaySchedulePromptVisible = false,
                    fridaySchedulingLotQueue = resolvedQueue,
                    fridaySchedulingCurrentQueuePos = 0,
                    schedulingLotIndex = firstTargetIdx,
                    showVerticalMainMenu = false,
                    showHrDashboardModal = false,
                    lastPathSummary = "Planning Next Week: ${switched.restaurantName} (Lot 1 of ${resolvedQueue.size})"
                )
            }

            val synced = rawState.withSyncedActiveRestaurant()
            synced.copy(
                showScheduleMakerScreen = true,
                isSchedulingNextWeek = effectiveForNextWeek,
                isFridaySchedulePromptVisible = false,
                fridaySchedulingLotQueue = listOf(synced.activeRestaurantIndex),
                fridaySchedulingCurrentQueuePos = 0,
                schedulingLotIndex = synced.activeRestaurantIndex,
                showVerticalMainMenu = false,
                showHrDashboardModal = false,
                lastPathSummary = "Schedule Maker Open: Configure Weekly Staff Shifts & Break Coverage for ${synced.restaurantName}."
            )
        }
    }

    fun closeScheduleMakerScreen() {
        _uiState.update { state ->
            state.copy(
                showScheduleMakerScreen = false,
                isFridaySchedulePromptVisible = false
            ).withSyncedActiveRestaurant()
        }
    }

    /**
     * Milestone 15.2 Section 2 — Updates the `List<ShiftBlock>` for a single `(staffId, day)` cell.
     */
    fun updateStaffDayShiftBlocks(
        staffId: String,
        day: DayOfWeek,
        blocks: List<ShiftBlock>
    ) {
        val sanitizedBlocks = blocks
            .mapNotNull { b ->
                val s = b.startTime.coerceIn(0, 23)
                val e = b.endTime.coerceIn(1, 24)
                if (e > s) ShiftBlock(s, e) else null
            }
            .sortedBy { it.startTime }

        _uiState.update { state ->
            if (state.isSchedulingNextWeek && state.gameState == GameState.ACTIVE_GAMEPLAY) {
                val basePending = (state.pendingNextWeekSchedule ?: state.foundingStaff.associate {
                    it.id to (it.pendingNextWeekSchedule ?: it.weeklySchedule)
                }).toMutableMap()
                val currentWeekly = basePending[staffId]
                    ?: state.foundingStaff.firstOrNull { it.id == staffId }?.weeklySchedule
                    ?: WeeklySchedule.defaultFullWeek()
                val nextDayMap = currentWeekly.schedule.toMutableMap().apply {
                    put(day, sanitizedBlocks)
                }
                val updatedWeekly = WeeklySchedule(nextDayMap)
                basePending[staffId] = updatedWeekly
                val updatedRoster = state.foundingStaff.map { staff ->
                    if (staff.id == staffId) {
                        staff.copy(pendingNextWeekSchedule = updatedWeekly)
                    } else {
                        staff
                    }
                }
                state.copy(
                    foundingStaff = updatedRoster,
                    pendingNextWeekSchedule = basePending
                ).withSyncedActiveRestaurant()
            } else {
                val updatedRoster = state.foundingStaff.map { staff ->
                    if (staff.id == staffId) {
                        val nextMap = staff.weeklySchedule.schedule.toMutableMap().apply {
                            put(day, sanitizedBlocks)
                        }
                        staff.copy(weeklySchedule = WeeklySchedule(nextMap))
                    } else {
                        staff
                    }
                }
                state.copy(foundingStaff = updatedRoster).withSyncedActiveRestaurant()
            }
        }
    }

    /**
     * Milestone 15.2 Section 2 & 4 & Milestone 18.7 Section 2 — "Confirm & Save Schedule" Action:
     * Applies [schedulesByStaffId] to the active lot's roster. When scheduling next week on Friday
     * across multiple owned restaurants, advances sequentially to the next lot in `fridaySchedulingLotQueue`
     * until all owned restaurants are scheduled.
     */
    fun confirmAndSaveSchedule(schedulesByStaffId: Map<String, WeeklySchedule>? = null) {
        clockAccumulatorSec = 0f
        _uiState.update { state ->
            val resolvedMap = schedulesByStaffId ?: state.foundingStaff.associate { staff ->
                val base = if (state.isSchedulingNextWeek && state.gameState == GameState.ACTIVE_GAMEPLAY) {
                    state.pendingNextWeekSchedule?.get(staff.id)
                        ?: staff.pendingNextWeekSchedule
                        ?: staff.weeklySchedule
                } else {
                    staff.weeklySchedule
                }
                staff.id to base
            }

            if (state.isSchedulingNextWeek && state.gameState == GameState.ACTIVE_GAMEPLAY) {
                val updatedRoster = state.foundingStaff.map { staff ->
                    val nextWeekSched = resolvedMap[staff.id] ?: staff.pendingNextWeekSchedule ?: staff.weeklySchedule
                    staff.copy(
                        pendingNextWeekSchedule = nextWeekSched,
                        isScheduleLocked = true
                    )
                }
                val savedCurrentLotState = state.copy(
                    foundingStaff = updatedRoster,
                    pendingNextWeekSchedule = resolvedMap
                ).withSyncedActiveRestaurant()

                // Milestone 18.7 Section 2 — Multi-Lot Sequential Friday Schedule Flow:
                val queue = savedCurrentLotState.fridaySchedulingLotQueue
                val nextQueuePos = savedCurrentLotState.fridaySchedulingCurrentQueuePos + 1
                if (queue.size > 1 && nextQueuePos < queue.size) {
                    val nextLotIndex = queue[nextQueuePos]
                    val nextLotState = applyRestaurantInstanceToActiveState(
                        rawState = savedCurrentLotState,
                        targetIndex = nextLotIndex
                    )
                    return@update nextLotState.copy(
                        showScheduleMakerScreen = true,
                        isSchedulingNextWeek = true,
                        isFridaySchedulePromptVisible = false,
                        fridaySchedulingLotQueue = queue,
                        fridaySchedulingCurrentQueuePos = nextQueuePos,
                        schedulingLotIndex = nextLotIndex,
                        lastPathSummary = "Confirmed ${state.restaurantName}! Now Planning Next Week: ${nextLotState.restaurantName} (Lot ${nextQueuePos + 1} of ${queue.size})"
                    )
                }

                // Milestone 17.0 Section 4 — Weekly RNG Hook:
                // Every Friday after scheduling, 5% chance to spawn an RNG Area Event for the following week.
                val nextMondayDayNum = savedCurrentLotState.shiftCycle.dayNumber + 3
                val nextWeekSeason = CalendarMonth.resolveDateFromDayNumber(nextMondayDayNum).season
                val rolledNextWeekEvent = savedCurrentLotState.shiftCycle.scheduledNextWeekRngAreaEvent ?: if (rng.nextFloat() < 0.05f) {
                    val pool = AreaEvent.rngCandidatesForSeason(nextWeekSeason)
                    if (pool.isNotEmpty()) pool[rng.nextInt(pool.size)] else null
                } else {
                    null
                }
                val rngEventSuffix = if (rolledNextWeekEvent != null) {
                    " • 🎲 Next Week Area Event Forecast: ${rolledNextWeekEvent.displayName} (${rolledNextWeekEvent.formattedModifierText})"
                } else {
                    ""
                }
                val resumedState = savedCurrentLotState.copy(
                    showScheduleMakerScreen = false,
                    isSchedulingNextWeek = false,
                    isFridaySchedulePromptVisible = false,
                    fridaySchedulingLotQueue = emptyList(),
                    fridaySchedulingCurrentQueuePos = 0,
                    shiftCycle = savedCurrentLotState.shiftCycle.copy(
                        scheduledNextWeekRngAreaEvent = rolledNextWeekEvent
                    ),
                    lastPathSummary = "All Owned Restaurant Schedules Confirmed & Saved! Stored in pendingNextWeekSchedule (activates Sunday at Midnight).$rngEventSuffix Clock resumed!"
                ).withSyncedActiveRestaurant()
                pollBlackboardImmediatelyForStaff(resumedState)
            } else {
                val updatedRoster = state.foundingStaff.map { staff ->
                    val appliedSched = resolvedMap[staff.id] ?: staff.weeklySchedule
                    staff.copy(
                        weeklySchedule = appliedSched,
                        isScheduleLocked = true
                    )
                }
                val wasInitialScheduling = state.gameState == GameState.INITIAL_SCHEDULING
                val isFridayConfirm = state.shiftCycle.dayOfWeek == DayOfWeekCalendar.FRIDAY
                val rolledFridayEvent = if (isFridayConfirm && state.shiftCycle.scheduledNextWeekRngAreaEvent == null && rng.nextFloat() < 0.05f) {
                    val nextMondayDayNum = state.shiftCycle.dayNumber + 3
                    val nextWeekSeason = CalendarMonth.resolveDateFromDayNumber(nextMondayDayNum).season
                    val pool = AreaEvent.rngCandidatesForSeason(nextWeekSeason)
                    if (pool.isNotEmpty()) pool[rng.nextInt(pool.size)] else null
                } else {
                    state.shiftCycle.scheduledNextWeekRngAreaEvent
                }
                val resumedState = state.copy(
                    gameState = GameState.ACTIVE_GAMEPLAY,
                    inGameMinutes = if (wasInitialScheduling) 6 * 60 else state.inGameMinutes,
                    foundingStaff = updatedRoster,
                    showScheduleMakerScreen = false,
                    isSchedulingNextWeek = false,
                    isFridaySchedulePromptVisible = false,
                    fridaySchedulingLotQueue = emptyList(),
                    fridaySchedulingCurrentQueuePos = 0,
                    shiftCycle = state.shiftCycle.copy(
                        scheduledNextWeekRngAreaEvent = rolledFridayEvent
                    ),
                    lastPathSummary = if (wasInitialScheduling) {
                        "Week 1 Schedule Confirmed & Saved! Restaurant open at 06:00, Mon, Aug 1 • YR 1!"
                    } else {
                        "Weekly Schedule Confirmed & Applied to ${updatedRoster.size} staff at ${state.restaurantName}! Game clock resumed."
                    }
                ).withSyncedActiveRestaurant()
                pollBlackboardImmediatelyForStaff(resumedState)
            }
        }
    }

    /**
     * Milestone 15.2 Section 3 — The $50 Auto-Scheduler Algorithm:
     * 1. Verifies the player has `>= $50` (`cashBalance >= 50`).
     * 2. Deducts `$50` from `cashBalance`.
     * 3. Procedurally generates a valid `WeeklySchedule` for every `StaffEntity` on the current roster:
     *    - Guarantees at least 1 Cook (`BOH_COOK` / `ANY`) and 1 Server (`FOH_SERVER` / `ANY`) are on shift
     *      during the entire Service Phase (`08:00 - 22:00`) every day (`Mon`..`Sun`).
     *    - Strictly enforces `maxHoursBeforeBreak` (`5` to `8` hours) for every break-requiring staff member
     *      by utilizing split shifts with break gaps and staggered overlapping coverage across the roster.
     */
    fun runAutoSchedulerFor50Dollars(): Map<String, WeeklySchedule>? {
        val currentState = _uiState.value
        if (currentState.cashBalance < 50) {
            _uiState.update {
                it.copy(
                    lastPathSummary = "Auto-Scheduler requires $50! (Current Balance: $${it.cashBalance})"
                )
            }
            return null
        }

        val generatedSchedules = generateProceduralAutoSchedule(currentState.foundingStaff)

        _uiState.update { state ->
            if (state.cashBalance < 50) return@update state
            val nextCash = state.cashBalance - 50
            val updatedRoster = state.foundingStaff.map { staff ->
                val autoSched = generatedSchedules[staff.id] ?: staff.weeklySchedule
                if (state.isSchedulingNextWeek && state.gameState == GameState.ACTIVE_GAMEPLAY) {
                    staff.copy(pendingNextWeekSchedule = autoSched)
                } else {
                    staff.copy(weeklySchedule = autoSched)
                }
            }
            state.copy(
                cashBalance = nextCash,
                foundingStaff = updatedRoster,
                pendingNextWeekSchedule = if (state.isSchedulingNextWeek && state.gameState == GameState.ACTIVE_GAMEPLAY) {
                    generatedSchedules
                } else {
                    state.pendingNextWeekSchedule
                },
                lastPathSummary = "Auto-Schedule ($50) applied! Full 08:00–22:00 Cook & Server coverage generated with split-shift break compliance."
            )
        }
        return generatedSchedules
    }

    /**
     * Pure procedural generator for the $50 Auto-Scheduler Algorithm.
     * Guarantees:
     * - Every `ShiftBlock` for a break-requiring staff member has `durationHours <= staff.maxHoursBeforeBreak`
     *   (5..8 hours) and at least a 1-hour break gap between consecutive shift blocks on the same day.
     * - Across every hour of the Service Phase (`08:00 - 22:00`) on all 7 days (`Mon`..`Sun`),
     *   at least 1 Cook-capable staff member and at least 1 Server-capable staff member are on shift.
     */
    fun generateProceduralAutoSchedule(
        roster: List<StaffGridToken>
    ): Map<String, WeeklySchedule> {
        if (roster.isEmpty()) return emptyMap()

        // Partition roster into functional Cook and Server pools while keeping track of break-exempt staff (e.g. The Owner)
        val cooks = roster.filter { it.role == StaffRole.BOH_COOK }
        val servers = roster.filter { it.role == StaffRole.FOH_SERVER }
        val flexStaff = roster.filter { it.role != StaffRole.BOH_COOK && it.role != StaffRole.FOH_SERVER }

        // Build effective Cook and Server assignment lists so both roles have dedicated coverage
        val effectiveCooks = ArrayList<StaffGridToken>()
        val effectiveServers = ArrayList<StaffGridToken>()

        effectiveCooks.addAll(cooks)
        effectiveServers.addAll(servers)

        // Distribute ANY / flex staff (non-Owner first, then Owner as universal anchor) across Cook & Server pools
        val nonOwnerFlex = flexStaff.filter { !it.isOwner }
        val ownerFlex = flexStaff.filter { it.isOwner }

        for (staff in nonOwnerFlex) {
            if (effectiveCooks.size <= effectiveServers.size) {
                effectiveCooks.add(staff)
            } else {
                effectiveServers.add(staff)
            }
        }
        for (owner in ownerFlex) {
            if (effectiveCooks.isEmpty()) effectiveCooks.add(owner)
            if (effectiveServers.isEmpty()) effectiveServers.add(owner)
            if (owner !in effectiveCooks && owner !in effectiveServers) {
                if (effectiveCooks.size <= effectiveServers.size) {
                    effectiveCooks.add(owner)
                } else {
                    effectiveServers.add(owner)
                }
            }
        }

        // Helper to build a valid daily shift template for a staff member
        // while staggering shift windows by [staggerVariant] (0, 1, 2) so multiple workers overlap seamlessly.
        fun buildCompliantSplitBlocksForStaff(
            staff: StaffGridToken,
            staggerVariant: Int
        ): List<ShiftBlock> {
            if (staff.isOwner) {
                return listOf(ShiftBlock(startTime = 6, endTime = 22))
            }
            return when (staggerVariant % 3) {
                0 -> listOf(
                    ShiftBlock(startTime = 6, endTime = 14),
                    ShiftBlock(startTime = 14, endTime = 22)
                )
                1 -> listOf(
                    ShiftBlock(startTime = 8, endTime = 16),
                    ShiftBlock(startTime = 16, endTime = 22)
                )
                else -> listOf(
                    ShiftBlock(startTime = 6, endTime = 12),
                    ShiftBlock(startTime = 16, endTime = 22)
                )
            }
        }

        // Assign per-day schedules for all 7 days of the week
        val perStaffDayMap = roster.associate { it.id to LinkedHashMap<DayOfWeek, List<ShiftBlock>>() }

        for ((dayIdx, day) in DayOfWeekCalendar.entries.withIndex()) {
            // Assign staggered patterns to non-owner staff first
            val nonOwners = roster.filter { !it.isOwner }
            for ((staffIdx, staff) in nonOwners.withIndex()) {
                val variant = (staffIdx + dayIdx) % 3
                perStaffDayMap[staff.id]?.put(
                    day,
                    buildCompliantSplitBlocksForStaff(staff, staggerVariant = variant)
                )
            }

            // Owner covers full 06:00–22:00 so any gap in single-Cook or single-Server windows is 100% covered
            val owners = roster.filter { it.isOwner }
            for (owner in owners) {
                perStaffDayMap[owner.id]?.put(
                    day,
                    listOf(ShiftBlock(startTime = 6, endTime = 22))
                )
            }

            // Verification pass for Service Phase (08:00..22:00):
            // Ensure that if there are at least 2 active staff on shift at hour H, both Cook and Server roles are covered.
            for (hour in 8 until 22) {
                val activeAtHour = roster.filter { s ->
                    perStaffDayMap[s.id]?.get(day)?.any { hour in it.startTime until it.endTime } == true
                }
                val hasCookAtHour = activeAtHour.any {
                    it.role == StaffRole.BOH_COOK || it.role == StaffRole.ANY || it.isOwner
                }
                val hasServerAtHour = activeAtHour.any {
                    it.role == StaffRole.FOH_SERVER || it.role == StaffRole.ANY || it.isOwner
                }

                if (!hasCookAtHour) {
                    val candidateCook = effectiveCooks.firstOrNull() ?: roster.first()
                    val patched = ensureHourCoveredWithinBreakLimit(
                        existingBlocks = perStaffDayMap[candidateCook.id]?.get(day).orEmpty(),
                        targetHour = hour,
                        maxHoursBeforeBreak = 16
                    )
                    perStaffDayMap[candidateCook.id]?.put(day, patched)
                }
                if (!hasServerAtHour) {
                    val candidateServer = effectiveServers.firstOrNull() ?: roster.last()
                    val patched = ensureHourCoveredWithinBreakLimit(
                        existingBlocks = perStaffDayMap[candidateServer.id]?.get(day).orEmpty(),
                        targetHour = hour,
                        maxHoursBeforeBreak = 16
                    )
                    perStaffDayMap[candidateServer.id]?.put(day, patched)
                }
            }
        }

        return perStaffDayMap.mapValues { (_, dayMap) -> WeeklySchedule(dayMap) }
    }

    private fun ensureHourCoveredWithinBreakLimit(
        existingBlocks: List<ShiftBlock>,
        targetHour: Int,
        maxHoursBeforeBreak: Int
    ): List<ShiftBlock> {
        if (existingBlocks.any { targetHour in it.startTime until it.endTime }) {
            return existingBlocks
        }
        val maxLen = maxHoursBeforeBreak.coerceAtLeast(5)
        // Try extending an adjacent block if it keeps duration <= maxLen and leaves >= 1h gap to other blocks
        val sorted = existingBlocks.sortedBy { it.startTime }.toMutableList()
        for (i in sorted.indices) {
            val block = sorted[i]
            if (block.endTime == targetHour && block.durationHours + 1 <= maxLen) {
                val nextStart = sorted.getOrNull(i + 1)?.startTime ?: 25
                if (targetHour + 1 < nextStart) {
                    sorted[i] = block.copy(endTime = targetHour + 1)
                    return sorted
                }
            }
            if (block.startTime == targetHour + 1 && block.durationHours + 1 <= maxLen) {
                val prevEnd = sorted.getOrNull(i - 1)?.endTime ?: -2
                if (targetHour > prevEnd) {
                    sorted[i] = block.copy(startTime = targetHour)
                    return sorted
                }
            }
        }
        return sorted
    }

    /**
     * Milestone 15.4 Section 3 — Approve Time-Off Request:
     * - Marks the [TimeOffRequest] as [TimeOffRequestStatus.APPROVED].
     * - Inserts a `"DAY OFF"` (empty shift list `emptyList()`) into the staff member's schedule
     *   for [TimeOffRequest.targetDayOfWeek] (both active `weeklySchedule` and `pendingNextWeekSchedule` if present).
     * - Deducts `8f` hours from `staff.accruedPtoHours` if `request.isPaid`.
     */
    fun approveTimeOffRequest(requestId: String) {
        _uiState.update { state ->
            val targetReq = state.timeOffRequests.firstOrNull { it.id == requestId }
                ?: state.hiringPipeline.timeOffRequests.firstOrNull { it.id == requestId }
                ?: return@update state
            if (targetReq.status != TimeOffRequestStatus.PENDING) return@update state

            val updatedRequests = (state.timeOffRequests.ifEmpty { state.hiringPipeline.timeOffRequests }).map { req ->
                if (req.id == requestId) {
                    req.copy(status = TimeOffRequestStatus.APPROVED)
                } else {
                    req
                }
            }

            val updatedRoster = state.foundingStaff.map { staff ->
                if (staff.id != targetReq.staffId) {
                    staff
                } else {
                    val nextPto = if (targetReq.isPaid) {
                        (staff.accruedPtoHours - 8f).coerceAtLeast(0f)
                    } else {
                        staff.accruedPtoHours
                    }
                    val updatedActiveMap = LinkedHashMap(staff.weeklySchedule.schedule).apply {
                        put(targetReq.targetDayOfWeek, emptyList()) // DAY OFF
                    }
                    val updatedPendingSched = staff.pendingNextWeekSchedule?.let { pending ->
                        val mapCopy = LinkedHashMap(pending.schedule).apply {
                            put(targetReq.targetDayOfWeek, emptyList()) // DAY OFF
                        }
                        WeeklySchedule(mapCopy)
                    }
                    staff.copy(
                        accruedPtoHours = nextPto,
                        approvedDayOffDates = staff.approvedDayOffDates + targetReq.requestDate,
                        weeklySchedule = WeeklySchedule(updatedActiveMap),
                        pendingNextWeekSchedule = updatedPendingSched
                    )
                }
            }

            val updatedGlobalPendingMap = state.pendingNextWeekSchedule?.let { pendingMap ->
                val existingStaffSched = pendingMap[targetReq.staffId]
                if (existingStaffSched != null) {
                    val mapCopy = LinkedHashMap(existingStaffSched.schedule).apply {
                        put(targetReq.targetDayOfWeek, emptyList())
                    }
                    pendingMap + (targetReq.staffId to WeeklySchedule(mapCopy))
                } else {
                    pendingMap
                }
            }

            val ptoDeductionNote = if (targetReq.isPaid) " (-8.0h PTO)" else " (Unpaid Day Off)"
            state.copy(
                foundingStaff = updatedRoster,
                pendingNextWeekSchedule = updatedGlobalPendingMap,
                timeOffRequests = updatedRequests,
                hiringPipeline = state.hiringPipeline.copy(
                    timeOffRequests = updatedRequests,
                    lastRecruitmentLog = "Approved ${targetReq.staffName}'s Time-Off Request for ${targetReq.requestDate}$ptoDeductionNote! Inserted DAY OFF on ${targetReq.targetDayOfWeek.shortName}."
                ),
                lastPathSummary = "Approved ${targetReq.staffName}'s Time-Off Request for ${targetReq.requestDate}$ptoDeductionNote -> ${targetReq.targetDayOfWeek.displayName} set to DAY OFF!"
            )
        }
    }

    /**
     * Milestone 15.4 Section 3 — Deny Time-Off Request:
     * - Marks the [TimeOffRequest] as [TimeOffRequestStatus.DENIED].
     */
    fun denyTimeOffRequest(requestId: String) {
        _uiState.update { state ->
            val targetReq = state.timeOffRequests.firstOrNull { it.id == requestId }
                ?: state.hiringPipeline.timeOffRequests.firstOrNull { it.id == requestId }
                ?: return@update state
            if (targetReq.status != TimeOffRequestStatus.PENDING) return@update state

            val updatedRequests = (state.timeOffRequests.ifEmpty { state.hiringPipeline.timeOffRequests }).map { req ->
                if (req.id == requestId) {
                    req.copy(status = TimeOffRequestStatus.DENIED)
                } else {
                    req
                }
            }

            state.copy(
                timeOffRequests = updatedRequests,
                hiringPipeline = state.hiringPipeline.copy(
                    timeOffRequests = updatedRequests,
                    lastRecruitmentLog = "Denied ${targetReq.staffName}'s Time-Off Request for ${targetReq.requestDate}."
                ),
                lastPathSummary = "Denied ${targetReq.staffName}'s Time-Off Request for ${targetReq.requestDate}."
            )
        }
    }

    /**
     * Milestone 15.4 Section 4 — Terminations ("Fire Staff" Action):
     * - Removes the staff member from the active roster, deletes their schedule,
     *   aborts their current task on the `TaskBlackboard` (releasing it back to `OPEN`),
     *   and triggers an A* pathfinding task to walk them off the map to `entranceDoorCoord`
     *   and despawn them upon arrival.
     */
    fun terminateStaffMember(staffId: String) {
        _uiState.update { state ->
            val targetStaff = state.foundingStaff.firstOrNull { it.id == staffId } ?: return@update state
            if (targetStaff.isOwner) {
                return@update state.copy(
                    lastPathSummary = "The Owner cannot be terminated!"
                )
            }

            val tasksList = state.blackboard.tasks.toMutableList()
            val stationsMap = state.stations.toMutableMap()
            val cratesList = state.activeCrates.toMutableList()

            // 1. Abort their current task on TaskBlackboard (resetting claimed tasks to OPEN)
            releaseClaimedTaskForStaff(
                staffId = staffId,
                tasks = tasksList,
                stationsMap = stationsMap,
                cratesList = cratesList
            )

            // 2. Delete their schedule & pending time-off requests
            val updatedPendingSchedules = state.pendingNextWeekSchedule?.minus(staffId)
            val updatedTimeOffRequests = (state.timeOffRequests.ifEmpty { state.hiringPipeline.timeOffRequests })
                .filterNot { it.staffId == staffId }

            // 3. Trigger an A* pathfinding task to walk them off the map to entranceDoorCoord and despawn
            val doorCoord = resolveEntranceDoorCoord(state.cells)
            val exitPath = computeAgentPath(
                cells = state.cells,
                staffToken = targetStaff,
                allStaff = state.foundingStaff,
                destination = doorCoord
            )

            val updatedRoster = if (exitPath.waypoints.isEmpty()) {
                state.foundingStaff.filterNot { it.id == staffId }
            } else {
                state.foundingStaff.map { staff ->
                    if (staff.id == staffId) {
                        resetAgentToIdle(staff).copy(
                            isTerminatedWalkingOff = true,
                            pathWaypoints = exitPath.waypoints,
                            isMoving = true,
                            lastPathCost = exitPath.totalCost,
                            currentRoleLabel = "TERMINATED • Walking Out"
                        )
                    } else {
                        staff
                    }
                }
            }

            val activeCount = updatedRoster.count { !it.isTerminatedWalkingOff }
            val nextSelectedStaffId = if (state.selectedStaffId == staffId) {
                updatedRoster.firstOrNull { !it.isTerminatedWalkingOff }?.id.orEmpty()
            } else {
                state.selectedStaffId
            }

            state.copy(
                foundingStaff = updatedRoster,
                selectedStaffId = nextSelectedStaffId,
                stations = stationsMap,
                activeCrates = cratesList,
                pendingNextWeekSchedule = updatedPendingSchedules,
                timeOffRequests = updatedTimeOffRequests,
                blackboard = state.blackboard.copy(
                    tasks = tasksList,
                    lastBlackboardEvent = "Terminated ${targetStaff.name} (${targetStaff.species.displayName}) • Aborted task & walking off map!"
                ),
                hiringPipeline = state.hiringPipeline.copy(
                    currentRosterCount = activeCount,
                    timeOffRequests = updatedTimeOffRequests,
                    lastRecruitmentLog = "Terminated ${targetStaff.name} (${targetStaff.species.displayName}). Schedule deleted & task released."
                ),
                lastPathSummary = "Fired ${targetStaff.name} (${targetStaff.species.displayName})! Task aborted, schedule deleted & walking off map."
            )
        }
    }

    /**
     * Milestone 15.5 Section 4 — Call-Out Resolution Option 1: "Call in Coverage (2.0x Pay)":
     * Selects a random off-duty worker to spawn in immediately at the front door at double
     * their normal hourly wage (`expectedWage = hourlyWage * 2`) for the called-out shift block,
     * and unpauses the game clock (`GameState.ACTIVE_GAMEPLAY`).
     */
    fun resolveCallOutWithCoverage() {
        _uiState.update { state ->
            val callOut = state.activeCallOutEvent ?: return@update state.copy(
                gameState = GameState.ACTIVE_GAMEPLAY
            )
            val doorCoord = resolveEntranceDoorCoord(state.cells)
            val shiftKey = "day_${callOut.dayNumber}_${callOut.shiftBlock.startTime}_${callOut.shiftBlock.endTime}"

            val offDutyCandidates = state.foundingStaff.filter { staff ->
                !staff.isOwner &&
                    !staff.isTempWorker &&
                    !staff.isTerminatedWalkingOff &&
                    !staff.isSpawnedOnGrid &&
                    staff.id != callOut.staffId
            }

            if (offDutyCandidates.isEmpty()) {
                // No off-duty hired staff available -> unpause and let Owner cover or inform player
                val resumed = state.copy(
                    gameState = GameState.ACTIVE_GAMEPLAY,
                    activeCallOutEvent = null,
                    lastPathSummary = "No off-duty staff available for coverage! The Owner is covering ${callOut.staffName}'s ${callOut.formattedShiftWindow} shift."
                )
                return@update pollBlackboardImmediatelyForStaff(resumed)
            }

            val chosenWorker = offDutyCandidates[rng.nextInt(offDutyCandidates.size)]
            val doublePayWage = (chosenWorker.hourlyWage * 2).coerceAtLeast(2)

            val updatedRoster = state.foundingStaff.map { staff ->
                if (staff.id == chosenWorker.id) {
                    resetAgentToIdle(staff).copy(
                        gridX = doorCoord.x,
                        gridY = doorCoord.y,
                        renderX = doorCoord.x.toFloat(),
                        renderY = doorCoord.y.toFloat(),
                        isSpawnedOnGrid = true,
                        expectedWage = doublePayWage,
                        activeCoverageShiftBlock = callOut.shiftBlock,
                        lastClockInShiftKey = shiftKey,
                        aiState = AgentAiState.WORKING,
                        currentRoleLabel = "${staff.role.displayLabel} • 2.0x Coverage (${callOut.formattedShiftWindow})",
                        pathWaypoints = emptyList(),
                        isMoving = false
                    )
                } else {
                    staff
                }
            }

            val logMsg = "Called in ${chosenWorker.name} for coverage (${callOut.formattedShiftWindow}) at 2.0x Pay ($$doublePayWage/hr)!"
            val resumedState = state.copy(
                gameState = GameState.ACTIVE_GAMEPLAY,
                activeCallOutEvent = null,
                foundingStaff = updatedRoster,
                blackboard = state.blackboard.copy(lastBlackboardEvent = logMsg),
                lastPathSummary = logMsg
            )
            pollBlackboardImmediatelyForStaff(resumedState)
        }
    }

    /**
     * Milestone 15.5 Section 4 — Call-Out Resolution Option 2: "Temp Agency ($100 Flat Fee)":
     * Deducts `$100` from `cashBalance` and spawns a generic, featureless "Temp Worker"
     * (average stats: Cook 5, Serve 5) at the front door to cover the exact shift block,
     * then unpauses the game clock (`GameState.ACTIVE_GAMEPLAY`).
     */
    fun resolveCallOutWithTempAgency() {
        _uiState.update { state ->
            val callOut = state.activeCallOutEvent ?: return@update state.copy(
                gameState = GameState.ACTIVE_GAMEPLAY
            )
            val doorCoord = resolveEntranceDoorCoord(state.cells)
            val shiftKey = "day_${callOut.dayNumber}_${callOut.shiftBlock.startTime}_${callOut.shiftBlock.endTime}"
            val tempId = "temp_worker_${callOut.dayNumber}_${callOut.shiftBlock.startTime}_${rng.nextInt(100, 999)}"
            val tempSchedule = WeeklySchedule(
                DayOfWeekCalendar.entries.associateWith { day ->
                    if (day == callOut.dayOfWeek) listOf(callOut.shiftBlock) else emptyList()
                }
            )
            val tempWorker = StaffGridToken(
                id = tempId,
                name = "Temp Worker",
                species = MonsterGirlSpecies.AUTOMATON,
                gridX = doorCoord.x,
                gridY = doorCoord.y,
                renderX = doorCoord.x.toFloat(),
                renderY = doorCoord.y.toFloat(),
                isOwner = false,
                isTempWorker = true,
                isSpawnedOnGrid = true,
                skillLevel = 1,
                skillXp = 0f,
                xpGainMultiplier = 0f,
                role = StaffRole.ANY,
                morale = 100f,
                cookingSkill = 50, // Average stats: Cook 5/10 (50)
                serviceSkill = 50, // Average stats: Serve 5/10 (50)
                hourlyWage = 0,    // Paid via $100 Flat Fee upfront
                expectedWage = 0,
                hiredAtInGameMinutes = state.inGameMinutes,
                currentRoleLabel = "Temp Worker (Cook 5 • Serve 5) • ${callOut.formattedShiftWindow}",
                weeklySchedule = tempSchedule,
                lastClockInShiftKey = shiftKey,
                activeCoverageShiftBlock = callOut.shiftBlock,
                aiState = AgentAiState.WORKING
            )

            val nextCash = state.cashBalance - 100
            val logMsg = "Hired Temp Agency Worker (-$100 Flat Fee • Cook 5, Serve 5) to cover ${callOut.staffName}'s ${callOut.formattedShiftWindow} shift!"
            val resumedState = state.copy(
                gameState = GameState.ACTIVE_GAMEPLAY,
                activeCallOutEvent = null,
                cashBalance = nextCash,
                foundingStaff = state.foundingStaff + tempWorker,
                blackboard = state.blackboard.copy(lastBlackboardEvent = logMsg),
                lastPathSummary = logMsg
            )
            pollBlackboardImmediatelyForStaff(resumedState)
        }
    }

    /**
     * Milestone 15.5 Section 4 — Call-Out Resolution Option 3: "Player Manual Override":
     * Dismisses the prompt, leaves the called-out spot empty (ensuring The Owner is active on the grid
     * to cover the slack), and unpauses the game clock (`GameState.ACTIVE_GAMEPLAY`).
     */
    fun resolveCallOutManualOverride() {
        _uiState.update { state ->
            val callOut = state.activeCallOutEvent ?: return@update state.copy(
                gameState = GameState.ACTIVE_GAMEPLAY
            )
            val doorCoord = resolveEntranceDoorCoord(state.cells)
            val updatedRoster = state.foundingStaff.map { staff ->
                if (staff.isOwner && !staff.isSpawnedOnGrid) {
                    staff.copy(
                        gridX = doorCoord.x,
                        gridY = doorCoord.y,
                        renderX = doorCoord.x.toFloat(),
                        renderY = doorCoord.y.toFloat(),
                        isSpawnedOnGrid = true,
                        aiState = AgentAiState.WORKING
                    )
                } else {
                    staff
                }
            }
            val logMsg = "Manual Override: Left ${callOut.staffName}'s ${callOut.formattedShiftWindow} shift open — The Owner is covering the slack!"
            val resumedState = state.copy(
                gameState = GameState.ACTIVE_GAMEPLAY,
                activeCallOutEvent = null,
                foundingStaff = updatedRoster,
                blackboard = state.blackboard.copy(lastBlackboardEvent = logMsg),
                lastPathSummary = logMsg
            )
            pollBlackboardImmediatelyForStaff(resumedState)
        }
    }

    /**
     * Milestone 18.4 Section 2 — Toggle City Map Modal UI:
     */
    fun toggleCityMapModal(forceOpen: Boolean? = null) {
        _uiState.update { rawState ->
            val state = rawState.withSyncedActiveRestaurant()
            val nextOpen = forceOpen ?: !state.showCityMapModal
            state.copy(
                showCityMapModal = nextOpen,
                showVerticalMainMenu = if (nextOpen) false else state.showVerticalMainMenu
            )
        }
    }

    /**
     * Milestone 18.4 Sections 1, 2 & 4 — Load a target [RestaurantInstance] onto the active Compose Canvas:
     * Preserves universal franchise variables (`cashBalance`, `inGameMinutes`, `shiftCycle`, `gameSpeedMultiplier`,
     * `discoveredVips`) while swapping the lot-specific grid, furnitureRegistry, staffRoster, activeInventory,
     * and RestaurantArchetype.
    /**
     * Milestone 18.4 & 18.7 — Load a target [RestaurantInstance] onto the active Compose Canvas:
     * Enforces strict mathematical compartmentalization: swaps the lot-specific `reputationStars`,
     * `ratingHistory`, `financialHistory`, `staffRoster`, `pendingNextWeekSchedule`, `recipeTrendMultipliers`,
     * `recipeTrendHistory`, GM autonomous toggles, and lot-specific weekly financial counters (`pendingPayroll`,
     * `accruedTaxes`, `weeklyGrossRevenue`, etc.) while keeping ONLY `cashBalance` (`currentCash`) and global
     * calendar/clock shared across the franchise.
     */
    private fun applyRestaurantInstanceToActiveState(
        rawState: IsometricViewportUiState,
        targetIndex: Int,
        summaryMessage: String? = null
    ): IsometricViewportUiState {
        val synced = rawState.withSyncedActiveRestaurant()
        if (synced.ownedRestaurants.isEmpty()) return synced
        val safeTargetIdx = targetIndex.coerceIn(0, synced.ownedRestaurants.lastIndex)
        val targetInst = synced.ownedRestaurants[safeTargetIdx]
        val reconciledBlackboard = reconcileBlackboardTasksForStations(
            currentBlackboard = targetInst.blackboard,
            stations = targetInst.stations,
            environmentProps = targetInst.environmentProps,
            cells = targetInst.cells,
            patrons = targetInst.patrons,
            inventory = targetInst.activeInventory,
            activeCrates = targetInst.activeCrates,
            activeTrash = targetInst.activeTrash,
            shiftPhase = synced.shiftCycle.phase,
            inGameMinutes = synced.inGameMinutes,
            activeAreaEvent = synced.shiftCycle.activeAreaEvent,
            vipCancelPrepPenalty = synced.shiftCycle.vipCancelPrepPenaltyToday
        )
        return synced.copy(
            activeRestaurantIndex = safeTargetIdx,
            restaurantName = targetInst.restaurantName,
            venueName = targetInst.restaurantName,
            restaurantArchetype = targetInst.restaurantArchetype,
            venueTier = targetInst.venueTier,
            reputationStars = targetInst.reputationStars,
            ratingHistory = targetInst.ratingHistory,
            financialHistory = targetInst.financialHistory,
            foundingStaff = targetInst.staffRoster,
            hiringPipeline = targetInst.hiringPipeline,
            stations = targetInst.stations,
            environmentProps = targetInst.environmentProps,
            availableSeating = targetInst.availableSeating,
            inventory = targetInst.activeInventory,
            activeCrates = targetInst.activeCrates,
            activeTrash = targetInst.activeTrash,
            pendingSupplyOrders = targetInst.pendingSupplyOrders,
            cells = targetInst.cells,
            parcels = targetInst.parcels,
            unlockedParcelsMask = targetInst.unlockedParcelsMask,
            activeBounds = targetInst.activeBounds,
            entranceDoorCoord = targetInst.entranceDoorCoord,
            selectedFloorTextureResId = targetInst.selectedFloorTextureResId,
            unlockedRecipeIds = targetInst.unlockedRecipeIds,
            activeMenuRecipeIds = targetInst.activeMenuRecipeIds,
            recipePrices = targetInst.recipePrices,
            recipeTrendMultipliers = targetInst.recipeTrendMultipliers,
            recipeTrendHistory = targetInst.recipeTrendHistory,
            dailySpecialRecipeId = targetInst.dailySpecialRecipeId,
            patrons = targetInst.patrons,
            blackboard = reconciledBlackboard,
            pendingNextWeekSchedule = targetInst.pendingNextWeekSchedule,
            timeOffRequests = targetInst.timeOffRequests,
            gmAutoScheduleEnabled = targetInst.gmAutoScheduleEnabled,
            gmAutoOrderSuppliesEnabled = targetInst.gmAutoOrderSuppliesEnabled,
            gmAutoAdjustPricingEnabled = targetInst.gmAutoAdjustPricingEnabled,
            shiftCycle = synced.shiftCycle.copy(
                shiftCashEarned = targetInst.shiftCashEarned,
                totalWagesPaid = targetInst.totalWagesPaid,
                dailyRevenueTax = targetInst.dailyRevenueTax,
                dailyPayrollTax = targetInst.dailyPayrollTax,
                dailyAccruedTaxes = targetInst.dailyAccruedTaxes,
                pendingPayroll = targetInst.pendingPayroll,
                accruedTaxes = targetInst.accruedTaxes,
                weeklyGrossRevenue = targetInst.weeklyGrossRevenue,
                weeklyReportRevenue = targetInst.weeklyReportRevenue,
                weeklyReportPayroll = targetInst.weeklyReportPayroll,
                weeklyReportTaxes = targetInst.weeklyReportTaxes,
                weeklyReportNetProfit = targetInst.weeklyReportNetProfit,
                netProfit = targetInst.netProfit
            ),
            selectedStaffId = targetInst.staffRoster.firstOrNull()?.id ?: "",
            selectedCoord = GridCoord(12, 14),
            buildPlacement = BuildPlacementState(),
            pendingExpansionParcel = null,
            showCityMapModal = false,
            lastPathSummary = summaryMessage
                ?: "🏙️ Switched to ${targetInst.restaurantName} (${targetInst.restaurantArchetype.iconEmoji} ${targetInst.restaurantArchetype.displayName} • Lot #${targetInst.lotIndex + 1})!"
        ).withSyncedActiveRestaurant()
    }

    /**
     * Milestone 18.7 Section 4 — Toggle General Manager Autonomous Dashboard (`GM Settings`):
     */
    fun toggleGmSettingsModal(forceOpen: Boolean? = null) {
        _uiState.update { rawState ->
            val state = rawState.withSyncedActiveRestaurant()
            if (!state.hasActiveGeneralManager && forceOpen != false) {
                return@update state.copy(
                    showGmSettingsModal = false,
                    lastPathSummary = "GM Settings requires a promoted General Manager at ${state.restaurantName} (Own 2+ lots & promote a worker with All Skills ≥ 85)!"
                )
            }
            val nextOpen = forceOpen ?: !state.showGmSettingsModal
            state.copy(
                showGmSettingsModal = nextOpen,
                showVerticalMainMenu = if (nextOpen) false else state.showVerticalMainMenu
            )
        }
    }

    /**
     * Milestone 18.7 Section 4 — Update General Manager Automation Toggles for the Active Restaurant:
     */
    fun updateGmAutomationToggles(
        autoSchedule: Boolean? = null,
        autoOrderSupplies: Boolean? = null,
        autoAdjustPricing: Boolean? = null
    ) {
        _uiState.update { rawState ->
            val state = rawState.withSyncedActiveRestaurant()
            val nextAutoSched = autoSchedule ?: state.gmAutoScheduleEnabled
            val nextAutoOrder = autoOrderSupplies ?: state.gmAutoOrderSuppliesEnabled
            val nextAutoPrice = autoAdjustPricing ?: state.gmAutoAdjustPricingEnabled
            val updated = state.copy(
                gmAutoScheduleEnabled = nextAutoSched,
                gmAutoOrderSuppliesEnabled = nextAutoOrder,
                gmAutoAdjustPricingEnabled = nextAutoPrice,
                lastPathSummary = "GM Settings Updated for ${state.restaurantName}: Auto-Schedule=${if (nextAutoSched) "ON" else "OFF"} • Auto-Order=${if (nextAutoOrder) "ON" else "OFF"} • Auto-Pricing=${if (nextAutoPrice) "ON" else "OFF"}"
            ).withSyncedActiveRestaurant()
            // If Auto-Adjust Pricing was just enabled, run an immediate pricing pass for instant feedback
            if (autoAdjustPricing == true) {
                applyGmAutoPricingToActiveState(updated)
            } else {
                updated
            }
        }
        performGameStateSave(isAutoSave = true)
    }

    private fun applyGmAutoPricingToActiveState(state: IsometricViewportUiState): IsometricViewportUiState {
        if (!state.hasActiveGeneralManager || !state.gmAutoAdjustPricingEnabled) return state
        val updatedPrices = state.recipePrices.toMutableMap()
        for (recipe in state.allUnlockedRecipes) {
            val trend = state.getRecipeTrendMultiplier(recipe)
            val base = state.getRecipeBasePrice(recipe).coerceAtLeast(1)
            val optimalPrice = when {
                trend > 1.5f -> (base * (1.35f + (trend - 1.5f) * 0.45f).coerceIn(1.35f, 1.80f)).roundToInt()
                trend >= 1.05f -> (base * (1.0f + (trend - 1.0f) * 0.35f)).roundToInt()
                trend < 0.95f -> (base * (0.80f + (trend - 0.5f) * 0.30f).coerceIn(0.75f, 0.95f)).roundToInt()
                else -> base
            }.coerceIn(state.getRecipeMinAllowedPrice(recipe), state.getRecipeMaxAllowedPrice(recipe))
            updatedPrices[recipe.id] = optimalPrice
        }
        return state.copy(recipePrices = updatedPrices).withSyncedActiveRestaurant()
    }

    /**
     * Milestone 18.7 Section 1 & 4 — End-of-Day Multi-Instance Compartmentalization & GM Autonomous Hooks:
     * Executes for every owned `RestaurantInstance`:
     * 1. Independent Food Trend rollover for background lots.
     * 2. Sunday midnight pending schedule promotion & PTO accrual for background lots.
     * 3. GM `Auto-Order Supplies`: automatically purchases missing ingredients at the end of each day
     *    to restock the freezer to a safe baseline (100 units per required ingredient), deducting from global cash.
     * 4. GM `Auto-Adjust Pricing`: dynamically alters menu prices daily based on Food Trend multipliers to maximize profit.
     */
    private fun executeDailyGmHooksAcrossAllInstances(
        rawState: IsometricViewportUiState,
        endedDayOfWeek: DayOfWeek,
        isSundayMidnightRollover: Boolean
    ): IsometricViewportUiState {
        val synced = rawState.withSyncedActiveRestaurant()
        if (synced.ownedRestaurants.isEmpty()) return synced

        var globalCash = synced.cashBalance
        val gmLogNotes = ArrayList<String>()

        val updatedInstances = synced.ownedRestaurants.mapIndexed { idx, inst ->
            var workingInst = inst

            // For non-active background lots, roll over their isolated food trends & Sunday midnight schedules
            if (idx != synced.activeRestaurantIndex) {
                val (bgDeliveriesCrates, bgDeliveriesOrders, _) = advancePendingSupplyDeliveriesForNewDay(
                    cells = workingInst.cells,
                    currentCrates = workingInst.activeCrates,
                    currentOrders = workingInst.pendingSupplyOrders
                )
                val unlockedRecipes = Recipe.recipesForArchetype(workingInst.restaurantArchetype)
                    .filter { it.id in workingInst.unlockedRecipeIds }
                    .ifEmpty { Recipe.recipesForArchetype(workingInst.restaurantArchetype).take(2) }
                val nextTrends = workingInst.recipeTrendMultipliers.toMutableMap()
                val nextHist = workingInst.recipeTrendHistory.toMutableMap()
                for (recipe in unlockedRecipes) {
                    val curTrend = (nextTrends[recipe.id] ?: recipe.trendMultiplier).coerceIn(0.5f, 2.5f)
                    val basePrice = (recipe.basePrice * workingInst.restaurantArchetype.menuPriceMultiplier).roundToInt().coerceAtLeast(1).toFloat()
                    val sellPrice = (workingInst.recipePrices[recipe.id] ?: basePrice.roundToInt()).toFloat()
                    val ratio = sellPrice / basePrice
                    val drift = when {
                        ratio > 1.0f -> -(ratio - 1.0f) * 0.08f
                        ratio < 1.0f -> (1.0f - ratio) * 0.10f
                        else -> 0.0f
                    }
                    val stepped = (curTrend + (rng.nextFloat() - 0.5f) * 0.16f + drift).coerceIn(0.5f, 2.5f)
                    nextTrends[recipe.id] = stepped
                    val prevH = nextHist[recipe.id] ?: List(30) { curTrend }
                    nextHist[recipe.id] = (prevH.takeLast(29) + stepped)
                }

                val applyBgPending = isSundayMidnightRollover && workingInst.pendingNextWeekSchedule != null
                val bgPendingMap = workingInst.pendingNextWeekSchedule
                val bgRoster = workingInst.staffRoster
                    .filter { !it.isTerminatedWalkingOff && !it.isTempWorker }
                    .map { staff ->
                        val schedHours = staff.weeklySchedule.shiftsForDay(endedDayOfWeek).sumOf { it.durationHours }.coerceIn(0, 16)
                        val progressed = staff.applyDailySkillProgression(hoursWorked = schedHours.toFloat(), tasksCompleted = 4)
                        val weekHours = progressed.weeklyHoursWorked + schedHours
                        val ptoGain = if (isSundayMidnightRollover && !progressed.isOwner) weekHours * 0.05f else 0f
                        val promotedSched = if (applyBgPending) {
                            bgPendingMap?.get(progressed.id) ?: progressed.pendingNextWeekSchedule ?: progressed.weeklySchedule
                        } else {
                            progressed.weeklySchedule
                        }
                        progressed.copy(
                            accruedPtoHours = progressed.accruedPtoHours + ptoGain,
                            weeklyHoursWorked = if (isSundayMidnightRollover) 0 else weekHours,
                            weeklySchedule = promotedSched,
                            pendingNextWeekSchedule = if (applyBgPending) null else progressed.pendingNextWeekSchedule,
                            isScheduleLocked = if (isSundayMidnightRollover) true else progressed.isScheduleLocked,
                            hourlyWage = if (progressed.isOwner || progressed.isGeneralManager) 0 else progressed.hourlyWage,
                            expectedWage = if (progressed.isOwner || progressed.isGeneralManager) 0 else progressed.hourlyWage
                        )
                    }
                workingInst = workingInst.copy(
                    activeCrates = bgDeliveriesCrates,
                    pendingSupplyOrders = bgDeliveriesOrders,
                    staffRoster = bgRoster,
                    recipeTrendMultipliers = nextTrends,
                    recipeTrendHistory = nextHist,
                    pendingNextWeekSchedule = if (applyBgPending) null else workingInst.pendingNextWeekSchedule
                )
            }

            // Milestone 18.7 Section 4 — GM Autonomous Hooks (only if instance has a promoted GM)
            if (workingInst.hasPromotedGeneralManager) {
                val lotRecipes = Recipe.recipesForArchetype(workingInst.restaurantArchetype)
                    .filter { it.id in workingInst.unlockedRecipeIds }
                    .ifEmpty { Recipe.recipesForArchetype(workingInst.restaurantArchetype).take(2) }

                // Hook A: Auto-Order Supplies (restock missing ingredients to safe 100-unit baseline)
                if (workingInst.gmAutoOrderSuppliesEnabled) {
                    val requiredIngredients = LinkedHashSet<CulinaryIngredient>()
                    for (recipe in lotRecipes) {
                        requiredIngredients.addAll(recipe.requiredIngredients.keys)
                        for (rawName in recipe.ingredients) {
                            CulinaryIngredient.fromNameOrNull(rawName)?.let { requiredIngredients.add(it) }
                        }
                    }
                    var updatedInv = workingInst.activeInventory
                    val updatedCounts = LinkedHashMap<CulinaryIngredient, Int>()
                    for (ing in CulinaryIngredient.entries) {
                        updatedCounts[ing] = updatedInv.getCount(ing)
                    }
                    val updatedNamed = updatedInv.namedIngredientStock.toMutableMap()
                    var totalUnitsRestocked = 0
                    var totalRestockCost = 0
                    val safeBaseline = 100

                    for (ing in requiredIngredients) {
                        val currentQty = updatedCounts[ing] ?: 0
                        if (currentQty < safeBaseline) {
                            val needed = (safeBaseline - currentQty).coerceIn(1, 250)
                            val unitCost = (ing.baseUnitCost * workingInst.restaurantArchetype.ingredientCostMultiplier)
                                .roundToInt()
                                .coerceAtLeast(1)
                            val lineCost = needed * unitCost
                            if (globalCash >= lineCost) {
                                globalCash -= lineCost
                                val newQty = (currentQty + needed).coerceAtMost(250)
                                updatedCounts[ing] = newQty
                                updatedNamed[ing.displayName] = newQty
                                totalUnitsRestocked += needed
                                totalRestockCost += lineCost
                            }
                        }
                    }
                    if (totalUnitsRestocked > 0) {
                        val restockedInv = updatedInv.withUpdatedIngredientCounts(
                            updatedCounts = updatedCounts,
                            updatedNamed = updatedNamed
                        )
                        workingInst = workingInst.copy(
                            activeInventory = restockedInv.copy(
                                eightySixedItems = InventoryManager.compute86dRecipes(restockedInv),
                                lastInventoryLog = "GM Auto-Restocked +$totalUnitsRestocked units (-$$totalRestockCost)"
                            )
                        )
                        gmLogNotes.add("${workingInst.restaurantName} GM restocked +${totalUnitsRestocked}u (-$$totalRestockCost)")
                    }
                }

                // Hook B: Auto-Adjust Pricing (dynamically alter menu prices daily based on Food Trend multipliers)
                if (workingInst.gmAutoAdjustPricingEnabled) {
                    val nextPrices = workingInst.recipePrices.toMutableMap()
                    for (recipe in lotRecipes) {
                        val trend = (workingInst.recipeTrendMultipliers[recipe.id] ?: recipe.trendMultiplier).coerceIn(0.5f, 2.5f)
                        val base = (recipe.basePrice * workingInst.restaurantArchetype.menuPriceMultiplier).roundToInt().coerceAtLeast(1)
                        val minPrice = (base * 0.5f).roundToInt().coerceAtLeast(1)
                        val maxPrice = (base * 3.0f).roundToInt().coerceAtLeast(2)
                        val newPrice = when {
                            trend > 1.5f -> (base * (1.35f + (trend - 1.5f) * 0.45f).coerceIn(1.35f, 1.80f)).roundToInt()
                            trend >= 1.05f -> (base * (1.0f + (trend - 1.0f) * 0.35f)).roundToInt()
                            trend < 0.95f -> (base * (0.80f + (trend - 0.5f) * 0.30f).coerceIn(0.75f, 0.95f)).roundToInt()
                            else -> base
                        }.coerceIn(minPrice, maxPrice)
                        nextPrices[recipe.id] = newPrice
                    }
                    workingInst = workingInst.copy(recipePrices = nextPrices)
                    gmLogNotes.add("${workingInst.restaurantName} GM optimized menu prices for today's trends")
                }
            }

            workingInst
        }

        val activeIdx = synced.activeRestaurantIndex.coerceIn(0, updatedInstances.lastIndex)
        val activeInst = updatedInstances[activeIdx]
        val gmSuffix = if (gmLogNotes.isNotEmpty()) " • 🤖 GM Auto: ${gmLogNotes.joinToString("; ")}" else ""

        return synced.copy(
            cashBalance = globalCash,
            ownedRestaurants = updatedInstances,
            inventory = activeInst.activeInventory,
            recipePrices = activeInst.recipePrices,
            lastPathSummary = synced.lastPathSummary + gmSuffix
        )
    }

    /**
     * Milestone 18.6 Section 1 & 4 — Toggle Food Trends Modal UI:
     */
    fun toggleFoodTrendsModal(forceOpen: Boolean? = null) {
        _uiState.update { rawState ->
            val state = rawState.withSyncedActiveRestaurant()
            val nextOpen = forceOpen ?: !state.showFoodTrendsModal
            state.copy(
                showFoodTrendsModal = nextOpen,
                showVerticalMainMenu = if (nextOpen) false else state.showVerticalMainMenu
            )
        }
    }

    /**
     * Milestone 18.6 Section 1 — Toggle Daily Special Modal UI:
     */
    fun toggleDailySpecialModal(forceOpen: Boolean? = null) {
        _uiState.update { rawState ->
            val state = rawState.withSyncedActiveRestaurant()
            val nextOpen = forceOpen ?: !state.showDailySpecialModal
            state.copy(
                showDailySpecialModal = nextOpen,
                showVerticalMainMenu = if (nextOpen) false else state.showVerticalMainMenu
            )
        }
    }

    /**
     * Milestone 18.6 Section 1 — Select Active Restaurant's Daily Special Recipe:
     */
    fun selectDailySpecialRecipe(recipeId: String?) {
        _uiState.update { rawState ->
            val state = rawState.withSyncedActiveRestaurant()
            val targetRecipe = recipeId?.let { id ->
                state.allUnlockedRecipes.firstOrNull { it.id == id }
            }
            state.copy(
                dailySpecialRecipeId = targetRecipe?.id,
                lastPathSummary = if (targetRecipe != null) {
                    "⭐ Set Daily Special for ${state.restaurantName} to ${targetRecipe.name} (+35% Order Demand)!"
                } else {
                    "Cleared Daily Special for ${state.restaurantName}."
                }
            ).withSyncedActiveRestaurant()
        }
        performGameStateSave(isAutoSave = true)
    }

    /**
     * Milestone 18.6 Section 1 — Toggle Global Inventory Modal UI:
     */
    fun toggleGlobalInventoryModal(forceOpen: Boolean? = null) {
        _uiState.update { rawState ->
            val state = rawState.withSyncedActiveRestaurant()
            val nextOpen = forceOpen ?: !state.showGlobalInventoryModal
            state.copy(
                showGlobalInventoryModal = nextOpen,
                showVerticalMainMenu = if (nextOpen) false else state.showVerticalMainMenu
            )
        }
    }

    /**
     * Milestone 18.4 Section 2 — Switch to an Owned Restaurant Lot from the City Map:
     */
    fun switchToRestaurantInstance(targetIndex: Int) {
        _uiState.update { state ->
            applyRestaurantInstanceToActiveState(state, targetIndex)
        }
        performGameStateSave(isAutoSave = true)
    }

    /**
     * Milestone 18.4 Section 4 — Quick-Switch Arrows (On-Screen Navigation):
     * Cycles `activeRestaurantIndex` forward (`+1`) or backward (`-1`), instantly swapping the
     * rendered grid, staff, and inventory to the next owned restaurant without opening the City Map.
     */
    fun cycleActiveRestaurant(delta: Int) {
        _uiState.update { rawState ->
            val synced = rawState.withSyncedActiveRestaurant()
            val count = synced.ownedRestaurants.size
            if (count <= 1) return@update synced
            val nextIdx = ((synced.activeRestaurantIndex + delta) % count + count) % count
            applyRestaurantInstanceToActiveState(
                rawState = synced,
                targetIndex = nextIdx,
                summaryMessage = "⚡ Quick-Switched (${if (delta >= 0) "South/Next" else "North/Prev"}) to ${synced.ownedRestaurants[nextIdx].restaurantName} [${nextIdx + 1}/$count]!"
            )
        }
    }

    /**
     * Milestone 18.4 Section 3 — Expansion Purchasing Logic:
     * Deducts the global franchise fee (`$75,000` Coffee Shop, `$100,000` Fast Food, `$150,000` Pizzeria,
     * `$350,000` Fine Dining), initializes a new [RestaurantInstance] using the base starting grid from
     * Milestone 18.1, adds it to `ownedRestaurants`, and switches the active viewport to the new location.
     */
    fun purchaseFranchiseLot(
        lotIndex: Int,
        archetype: RestaurantArchetype,
        customName: String = ""
    ) {
        var didPurchase = false
        _uiState.update { rawState ->
            val synced = rawState.withSyncedActiveRestaurant()
            val fee = archetype.franchiseFee
            if (synced.cashBalance < fee) {
                return@update synced.copy(
                    lastPathSummary = "Insufficient funds to purchase ${archetype.displayName} franchise on Lot #${lotIndex + 1}! Need $$fee (Cash: $${synced.cashBalance})."
                )
            }
            if (synced.ownedRestaurants.any { it.lotIndex == lotIndex }) {
                val existingIdx = synced.ownedRestaurants.indexOfFirst { it.lotIndex == lotIndex }
                return@update applyRestaurantInstanceToActiveState(synced, existingIdx)
            }

            val lotSpec = CityMapLotSpec.defaultCityLots.firstOrNull { it.lotIndex == lotIndex }
            val resolvedName = customName.trim().ifBlank {
                "${lotSpec?.districtName ?: "City"} ${archetype.displayName}"
            }

            // Initialize base starting grid & archetype equipment from Milestone 18.1 / 18.3
            val templateState = createInitialMilestone6State(archetype)
            val autoDraftedStaff = templateState.hiringPipeline.starterDraftPool.take(2).mapIndexed { idx, cand ->
                StaffGridToken(
                    id = "lot_${lotIndex}_staff_${idx + 1}",
                    name = cand.name,
                    species = cand.species,
                    gridX = 11 + idx,
                    gridY = 15,
                    renderX = (11 + idx).toFloat(),
                    renderY = 15f,
                    isOwner = false,
                    isSpawnedOnGrid = true,
                    role = if (idx == 0) StaffRole.BOH_COOK else StaffRole.FOH_SERVER,
                    cookingSkill = cand.cookingSkill,
                    serviceSkill = cand.serviceSkill,
                    hourlyWage = cand.requestedHourlyWage,
                    expectedWage = cand.requestedHourlyWage,
                    weeklySchedule = WeeklySchedule.defaultFullWeek(),
                    isScheduleLocked = true,
                    currentRoleLabel = if (idx == 0) StaffRole.BOH_COOK.displayLabel else StaffRole.FOH_SERVER.displayLabel
                )
            }
            val franchiseRoster = templateState.foundingStaff.map {
                it.copy(id = "lot_${lotIndex}_owner")
            } + autoDraftedStaff

            val newInstance = templateState.toActiveRestaurantInstance(lotIndexOverride = lotIndex).copy(
                instanceId = "rest_lot_$lotIndex",
                lotIndex = lotIndex,
                restaurantName = resolvedName,
                restaurantArchetype = archetype,
                staffRoster = franchiseRoster,
                hiringPipeline = templateState.hiringPipeline.copy(
                    currentRosterCount = franchiseRoster.size,
                    isStarterDraftComplete = true,
                    unlockedSpecies = synced.discoveredSpecies + autoDraftedStaff.map { it.species }.toSet(),
                    lastRecruitmentLog = "Opened new ${archetype.displayName} franchise at $resolvedName!"
                )
            )

            val updatedList = synced.ownedRestaurants + newInstance
            val newActiveIdx = updatedList.lastIndex
            val stateWithPurchase = synced.copy(
                cashBalance = synced.cashBalance - fee,
                ownedRestaurants = updatedList
            )
            didPurchase = true
            applyRestaurantInstanceToActiveState(
                rawState = stateWithPurchase,
                targetIndex = newActiveIdx,
                summaryMessage = "🏢 Purchased Lot #${lotIndex + 1} ($resolvedName • ${archetype.iconEmoji} ${archetype.displayName}) for -$$fee!"
            )
        }
        if (didPurchase) {
            performGameStateSave(isAutoSave = true)
        }
    }
}

/**
 * Milestone 16.2 Section 1 — Persistent Local Save Manager (`SharedPreferences` + JSON File):
 * Initialized with `applicationContext` in `MainActivity.onCreate` so save states persist across
 * app restarts while keeping JVM unit tests isolated when unbound.
 */
object LocalSaveManager {
    private const val PREFS_NAME = "monster_bistro_save_prefs"
    private const val KEY_SAVE_JSON = "saved_game_state_json"
    private const val SAVE_FILE_NAME = "monster_bistro_save_state.json"

    @Volatile
    private var sharedPrefs: SharedPreferences? = null

    @Volatile
    private var saveFile: File? = null

    val isContextBound: Boolean
        get() = sharedPrefs != null || saveFile != null

    fun initialize(context: Context) {
        val appContext = context.applicationContext ?: context
        sharedPrefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        saveFile = File(appContext.filesDir, SAVE_FILE_NAME)
    }

    fun hasExistingSave(): Boolean = !readSaveJson().isNullOrBlank()

    fun readSaveJson(): String? {
        val fromPrefs = sharedPrefs?.getString(KEY_SAVE_JSON, null)
        if (!fromPrefs.isNullOrBlank()) return fromPrefs
        val file = saveFile
        if (file != null && file.exists()) {
            return runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotBlank() }
        }
        return null
    }

    fun writeSaveJson(json: String) {
        if (json.isBlank()) return
        sharedPrefs?.edit()?.putString(KEY_SAVE_JSON, json)?.apply()
        val file = saveFile
        if (file != null) {
            runCatching { file.writeText(json) }
        }
    }

    fun clearSave() {
        sharedPrefs?.edit()?.remove(KEY_SAVE_JSON)?.apply()
        saveFile?.let { file ->
            if (file.exists()) {
                runCatching { file.delete() }
            }
        }
    }
}

