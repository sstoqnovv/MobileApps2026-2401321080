package com.example.maintenancelog.ui.stats

data class CategorySpending(
    val category: String,
    val entryCount: Int,
    val totalCost: Double,
    val averageCost: Double,
    val percentageOfTotal: Double
)

data class StatsUiState(
    val totalEntries: Int = 0,
    val totalCost: Double = 0.0,
    val averageCost: Double = 0.0,
    val categories: List<CategorySpending> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
