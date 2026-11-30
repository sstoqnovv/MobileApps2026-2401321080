package com.example.maintenancelog

import com.example.maintenancelog.data.local.MaintenanceLogEntity
import com.example.maintenancelog.fakes.FakeMaintenanceRepository
import com.example.maintenancelog.ui.stats.StatsViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class StatsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeMaintenanceRepository()

    @Test
    fun `calculates totals and category breakdown sorted by total`() = runTest {
        repository.logs.value = listOf(
            log(id = 1L, title = "Oil change", category = "Engine", cost = 50.0),
            log(id = 2L, title = "Brake pads", category = "Brakes", cost = 120.0),
            log(id = 3L, title = "Second oil change", category = "engine", cost = 30.0)
        )

        val viewModel = StatsViewModel(repository)
        val state = viewModel.uiState.value

        assertEquals(3, state.totalEntries)
        assertEquals(200.0, state.totalCost, 0.001)
        assertEquals(200.0 / 3.0, state.averageCost, 0.001)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(2, state.categories.size)

        val brakes = state.categories[0]
        assertEquals("Brakes", brakes.category)
        assertEquals(1, brakes.entryCount)
        assertEquals(120.0, brakes.totalCost, 0.001)
        assertEquals(120.0, brakes.averageCost, 0.001)
        assertEquals(60.0, brakes.percentageOfTotal, 0.001)

        val engine = state.categories[1]
        assertEquals("Engine", engine.category)
        assertEquals(2, engine.entryCount)
        assertEquals(80.0, engine.totalCost, 0.001)
        assertEquals(40.0, engine.averageCost, 0.001)
        assertEquals(40.0, engine.percentageOfTotal, 0.001)
    }

    @Test
    fun `empty repository produces empty state`() = runTest {
        val viewModel = StatsViewModel(repository)
        val state = viewModel.uiState.value

        assertEquals(0, state.totalEntries)
        assertEquals(0.0, state.totalCost, 0.001)
        assertEquals(0.0, state.averageCost, 0.001)
        assertTrue(state.categories.isEmpty())
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }

    @Test
    fun `zero total cost keeps percentages at zero`() = runTest {
        repository.logs.value = listOf(
            log(id = 1L, title = "Free check", category = "Inspection", cost = 0.0),
            log(id = 2L, title = "Another free check", category = "Inspection", cost = 0.0)
        )

        val viewModel = StatsViewModel(repository)
        val state = viewModel.uiState.value

        assertEquals(2, state.totalEntries)
        assertEquals(0.0, state.totalCost, 0.001)
        assertEquals(0.0, state.averageCost, 0.001)
        assertEquals(1, state.categories.size)
        assertEquals(0.0, state.categories.single().percentageOfTotal, 0.001)
    }

    private fun log(
        id: Long,
        title: String,
        category: String,
        cost: Double
    ): MaintenanceLogEntity =
        MaintenanceLogEntity(
            id = id,
            title = title,
            description = "$title description",
            category = category,
            date = id * 1_000L,
            cost = cost
        )
}
