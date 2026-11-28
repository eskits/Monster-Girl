package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.DayOfWeekCalendar
import com.example.model.ShiftBlock
import com.example.model.StaffRole
import com.example.model.WeeklySchedule
import com.example.ui.AssetRegistry
import com.example.ui.FurnitureCategory
import com.example.ui.IsoDirection
import com.example.viewmodel.IsometricGridViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Monster Girl Bistro", appName)
  }

  @Test
  fun `verify dynamic loadFurnitureBundle groups directional assets in AssetRegistry`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val registry = AssetRegistry.initialize(context)
    assertTrue(registry.isNotEmpty())
    assertTrue(registry.values.all { it.yOffset == 0f })

    val counter01 = AssetRegistry.allAssets["counter01"]
    assertNotNull(counter01)
    assertEquals(5, counter01!!.rotationSprites.size)
    assertEquals(R.drawable.counter01_a, counter01.rotationSprites[0])
    assertEquals(R.drawable.counter01_b, counter01.rotationSprites[1])
    assertEquals(R.drawable.counter01_c, counter01.rotationSprites[2])
    assertEquals(R.drawable.counter01_d, counter01.rotationSprites[3])
    assertEquals(R.drawable.counter01_e, counter01.rotationSprites[4])

    val chair01 = AssetRegistry.allAssets["chair01"]
    assertNotNull(chair01)
    assertEquals(R.drawable.chair01a, chair01!!.directionalSprites[IsoDirection.SW])
    assertEquals(R.drawable.chair01b, chair01.directionalSprites[IsoDirection.SE])
    assertEquals(R.drawable.chair01c, chair01.directionalSprites[IsoDirection.NW])
    assertEquals(R.drawable.chair01d, chair01.directionalSprites[IsoDirection.NE])

    assertTrue(FurnitureCategory.entries.all { cat ->
      AssetRegistry.allAssets.values.any { it.category == cat }
    })
  }

  @Test
  fun `verify MainActivity launches without crash on startup`() {
    val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java).setup()
    val activity = controller.get()
    assertNotNull(activity)
  }

  @Test
  fun `verify Milestone 15_2 floor textures, 50 dollar Auto-Scheduler, and Friday 06_00 schedule rollover`() {
    val vm = IsometricGridViewModel()
    val initialState = vm.uiState.value

    // 1. Custom Floor Textures & Zone Toggle default state
    assertFalse(initialState.showZoneOverlay)
    assertTrue(initialState.cells.all { it.floorTextureResId == R.drawable.floor_wood_1 })
    vm.toggleZoneOverlay()
    assertTrue(vm.uiState.value.showZoneOverlay)
    vm.toggleZoneOverlay()
    assertFalse(vm.uiState.value.showZoneOverlay)

    // 2. Draft 2 starter Monster Girls and test $50 Auto-Scheduler
    val pool = vm.uiState.value.hiringPipeline.starterDraftPool
    vm.selectStarterMonsterGirls(pool[0].candidateId, pool[1].candidateId)
    val cashBefore = vm.uiState.value.cashBalance
    val autoSchedules = vm.runAutoSchedulerFor50Dollars()
    assertNotNull(autoSchedules)
    assertEquals(cashBefore - 50, vm.uiState.value.cashBalance)

    val roster = vm.uiState.value.foundingStaff
    for (day in DayOfWeekCalendar.entries) {
      for (hour in 8 until 22) {
        val activeAtHour = roster.filter { it.weeklySchedule.isScheduledAtHour(day, hour) }
        assertTrue(activeAtHour.any { it.role == StaffRole.BOH_COOK || it.role == StaffRole.ANY || it.isOwner })
        assertTrue(activeAtHour.any { it.role == StaffRole.FOH_SERVER || it.role == StaffRole.ANY || it.isOwner })
      }
    }

    // 3. Confirm Week 1 schedule and advance to Friday (Day 5) at 06:00 -> verify Friday hook triggers
    vm.confirmAndSaveSchedule(autoSchedules)
    repeat(4) { vm.startNextDayShift() } // Day 1 (Mon) -> Day 5 (Fri) at 06:00
    assertEquals(DayOfWeekCalendar.FRIDAY, vm.uiState.value.shiftCycle.dayOfWeek)
    assertEquals(6 * 60, vm.uiState.value.inGameMinutes)
    assertTrue(vm.uiState.value.isFridaySchedulePromptVisible)

    // 4. Open Schedule Maker for next week, save pendingNextWeekSchedule, and verify Sunday -> Monday midnight rollover
    vm.openScheduleMakerScreen(forNextWeek = true)
    val customSplit = WeeklySchedule(
      DayOfWeekCalendar.entries.associateWith {
        listOf(ShiftBlock(6, 11), ShiftBlock(17, 22))
      }
    )
    val pendingMap = vm.uiState.value.foundingStaff.associate { it.id to customSplit }
    vm.confirmAndSaveSchedule(pendingMap)
    assertNotNull(vm.uiState.value.pendingNextWeekSchedule)

    // Advance Fri -> Sat (Day 6) -> Sun (Day 7) -> Mon (Day 8)
    vm.startNextDayShift() // Sat
    vm.startNextDayShift() // Sun
    assertNotNull(vm.uiState.value.pendingNextWeekSchedule)
    vm.startNextDayShift() // Mon (Midnight Sunday rollover!)
    assertEquals(DayOfWeekCalendar.MONDAY, vm.uiState.value.shiftCycle.dayOfWeek)
    assertNull(vm.uiState.value.pendingNextWeekSchedule)
    assertEquals(
      listOf(ShiftBlock(6, 11), ShiftBlock(17, 22)),
      vm.uiState.value.foundingStaff.first().weeklySchedule.shiftsForDay(DayOfWeekCalendar.MONDAY)
    )
  }
}
