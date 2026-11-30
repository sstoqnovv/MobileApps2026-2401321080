package com.example.maintenancelog.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.maintenancelog.data.local.MaintenanceLogEntity
import com.example.maintenancelog.data.repository.MaintenanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

@HiltViewModel
class StatsViewModel @Inject constructor(
    repository: MaintenanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        repository.getAllLogs()
            .onEach { logs ->
                _uiState.value = buildStats(logs)
            }
            .catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: LOAD_ERROR
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun buildStats(logs: List<MaintenanceLogEntity>): StatsUiState {
        val totalEntries = logs.size
        val totalCost = logs.sumOf { log -> log.cost }
        val categories = logs
            .groupBy { log ->
                log.category.trim().ifBlank { UNCATEGORIZED }.lowercase(Locale.ROOT)
            }
            .map { (_, categoryLogs) ->
                val categoryTotal = categoryLogs.sumOf { log -> log.cost }
                val categoryCount = categoryLogs.size
                val categoryName = categoryLogs.first().category.trim()
                    .ifBlank { UNCATEGORIZED }
                CategorySpending(
                    category = categoryName,
                    entryCount = categoryCount,
                    totalCost = categoryTotal,
                    averageCost = categoryTotal / categoryCount,
                    percentageOfTotal = if (totalCost > 0.0) {
                        categoryTotal / totalCost * 100.0
                    } else {
                        0.0
                    }
                )
            }
            .sortedWith(
                compareByDescending<CategorySpending> { it.totalCost }
                    .thenBy { it.category.lowercase(Locale.ROOT) }
            )

        return StatsUiState(
            totalEntries = totalEntries,
            totalCost = totalCost,
            averageCost = if (totalEntries > 0) totalCost / totalEntries else 0.0,
            categories = categories,
            isLoading = false
        )
    }

    private companion object {
        const val UNCATEGORIZED = "Uncategorized"
        const val LOAD_ERROR = "Failed to load statistics."
    }
}
