package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.Milestone1IsometricScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.IsometricGridViewModel
import com.example.viewmodel.LocalSaveManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocalSaveManager.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MonsterGirlTycoonApp()
            }
        }
    }
}

@Composable
fun MonsterGirlTycoonApp(
    gridViewModel: IsometricGridViewModel = viewModel()
) {
    val uiState by gridViewModel.uiState.collectAsStateWithLifecycle()

    Milestone1IsometricScreen(
        uiState = uiState,
        onSelectTile = gridViewModel::selectTile,
        onSelectStaff = gridViewModel::selectStaffMember,
        onAnnexParcel = gridViewModel::annexParcel,
        onAnnexNextParcel = gridViewModel::annexNextAdjacentParcel,
        onUpgradeSelectedStation = gridViewModel::upgradeSelectedStation,
        onPaintZone = gridViewModel::paintZoneAtSelectedTile,
        onCycleStyleTheme = gridViewModel::cycleVenueStyleTheme,
        onToggleParcelOverlay = gridViewModel::toggleParcelExpansionOverlay,
        onToggleGridCoords = gridViewModel::toggleGridCoordinates,
        onToggleSpeciesCodex = gridViewModel::toggleSpeciesCodexSheet,
        onToggleStarterCandidate = gridViewModel::toggleStarterCandidateSelection,
        onConfirmStarterDraft = gridViewModel::confirmStarterDraftSelection,
        onRerollStarterDraft = gridViewModel::rerollStarterDraftPool,
        onSpawnOnlineApp = { gridViewModel.spawnOnlineApplication(forceSpawn = true) },
        onSpawnWalkIn = { gridViewModel.spawnWalkInApplicant(forceSpawn = true) },
        onAcceptApplicant = gridViewModel::acceptApplicant,
        onRejectApplicant = gridViewModel::rejectApplicant,
        onToggleAutonomousAi = gridViewModel::toggleAutonomousAi,
        onNudgeYOffset = gridViewModel::nudgeSelectedItemYOffset,
        onCycleAsset = gridViewModel::cycleSelectedTileAsset,
        onRotateAsset = gridViewModel::rotateSelectedTileAsset,
        onToggleBuildMode = { gridViewModel.toggleBuildMode() },
        onToggleBuildShop = { gridViewModel.toggleBuildShopMenu() },
        onSelectShopCategory = gridViewModel::selectBuildShopCategory,
        onBuyFurnitureItem = gridViewModel::beginFurniturePlacement,
        onRotatePendingPlacement = gridViewModel::rotatePendingPlacement,
        onCancelPlacement = gridViewModel::cancelFurniturePlacement,
        onStartNextDayShift = gridViewModel::startNextDayShift,
        onToggleShiftSpeed = gridViewModel::toggleShiftSpeedMultiplier,
        onFastForwardToClosing = gridViewModel::fastForwardToClosingTime,
        onToggleZonePaintMode = { gridViewModel.toggleZonePaintMode() },
        onSelectBuildPaintZone = gridViewModel::selectBuildPaintZone,
        onPaintTileOnDrag = gridViewModel::paintZoneOnTileDrag,
        onDeselectStaff = gridViewModel::deselectStaff,
        onToggleStaffRole = gridViewModel::toggleStaffRole,
        onSetStaffRole = gridViewModel::setStaffRole,
        onSkipDayFive = gridViewModel::skipDayFiveConditional,
        onToggleHrDashboard = { gridViewModel.toggleHrDashboardModal() },
        onToggleSupplyModal = { gridViewModel.toggleSupplyOrderModal() },
        onOrderSupplyCrates = { ingredientType, isEmergencyCourier ->
            gridViewModel.orderSupplyCrates(ingredientType, isEmergencyCourier, crateCount = 1)
        },
        onOrderSupplyOffer = gridViewModel::orderSupplyOffer,
        onToggleVerticalMenu = { gridViewModel.toggleVerticalMainMenu() },
        onConfirmParcelExpansion = gridViewModel::confirmPendingParcelExpansion,
        onDismissParcelExpansion = gridViewModel::dismissPendingParcelExpansion,
        onDragPlacementStartOrMove = gridViewModel::onDragPlacementStartOrMove,
        onDragPlacementRelease = gridViewModel::onDragPlacementRelease,
        onOpenPlacedItemsDirectory = gridViewModel::openPlacedItemsDirectory,
        onSelectBuildMenuTab = gridViewModel::selectBuildMenuTab,
        onSelectPlacedEntityFromOutliner = gridViewModel::selectPlacedEntityFromOutliner,
        onClearSelectedPlacedEntity = gridViewModel::clearSelectedPlacedEntity,
        onRotateSelectedPlacedEntity = gridViewModel::rotateSelectedPlacedEntity,
        onMoveSelectedPlacedEntity = gridViewModel::moveSelectedPlacedEntity,
        onDeleteSelectedPlacedEntity = gridViewModel::deleteSelectedPlacedEntity,
        onSelectInputMode = gridViewModel::setBuildInputMode,
        onSelectWalkInApplicant = gridViewModel::openApplicantReview,
        onReviewApplicant = gridViewModel::openApplicantReview,
        onDismissApplicantReview = gridViewModel::dismissApplicantReview,
        onOfferJobToApplicant = gridViewModel::offerJobToApplicant,
        onToggleMenuPricing = { gridViewModel.toggleMenuPricingModal() },
        onAdjustRecipePrice = gridViewModel::adjustRecipePrice,
        onResetRecipePrices = gridViewModel::resetRecipePricesToBase,
        onConfirmInitialSchedule = gridViewModel::confirmInitialScheduleAndStartRestaurant,
        onToggleZoneOverlay = { gridViewModel.toggleZoneOverlay() },
        onCycleFloorTexture = gridViewModel::cycleFloorWoodTexture,
        onOpenScheduleMaker = gridViewModel::openScheduleMakerScreen,
        onCloseScheduleMaker = gridViewModel::closeScheduleMakerScreen,
        onUpdateStaffDayShifts = gridViewModel::updateStaffDayShiftBlocks,
        onConfirmAndSaveSchedule = { schedules ->
            gridViewModel.confirmAndSaveSchedule(schedules)
        },
        onRunAutoScheduler = gridViewModel::runAutoSchedulerFor50Dollars,
        onApproveTimeOffRequest = gridViewModel::approveTimeOffRequest,
        onDenyTimeOffRequest = gridViewModel::denyTimeOffRequest,
        onTerminateStaff = gridViewModel::terminateStaffMember,
        onResolveCallOutCoverage = gridViewModel::resolveCallOutWithCoverage,
        onResolveCallOutTempAgency = gridViewModel::resolveCallOutWithTempAgency,
        onResolveCallOutManualOverride = gridViewModel::resolveCallOutManualOverride,
        onSaveGame = gridViewModel::saveGameManually,
        onToggleRecipeShop = { gridViewModel.toggleRecipeShopScreen() },
        onUnlockRecipe = gridViewModel::unlockRecipe,
        onToggleRecipeOnActiveMenu = gridViewModel::toggleRecipeOnActiveMenu,
        onStartNewGame = { name, archetype ->
            gridViewModel.startNewGameWithRestaurantName(name, archetype)
        },
        onToggleCityMap = { gridViewModel.toggleCityMapModal() },
        onSwitchRestaurant = gridViewModel::switchToRestaurantInstance,
        onCycleActiveRestaurant = gridViewModel::cycleActiveRestaurant,
        onPurchaseFranchiseLot = gridViewModel::purchaseFranchiseLot,
        onToggleFoodTrends = { gridViewModel.toggleFoodTrendsModal() },
        onToggleDailySpecial = { gridViewModel.toggleDailySpecialModal() },
        onSelectDailySpecial = gridViewModel::selectDailySpecialRecipe,
        onToggleGlobalInventory = { gridViewModel.toggleGlobalInventoryModal() },
        modifier = Modifier.fillMaxSize()
    )
}

