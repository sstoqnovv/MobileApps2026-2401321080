package com.example.maintenancelog.ui.stats

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.maintenancelog.R
import com.example.maintenancelog.databinding.ActivityStatsBinding
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import java.text.NumberFormat
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StatsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatsBinding
    private val viewModel: StatsViewModel by viewModels()
    private val categoryAdapter = CategoryStatsAdapter()
    private val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setTitle(R.string.stats_title)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.categoryRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.categoryRecyclerView.adapter = categoryAdapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state -> render(state) }
            }
        }
    }

    private fun render(state: StatsUiState) {
        val hasEntries = state.totalEntries > 0
        binding.loadingIndicator.isVisible = state.isLoading
        binding.summaryCard.isVisible = !state.isLoading && hasEntries
        binding.categoryHeader.isVisible = !state.isLoading && hasEntries
        binding.categoryRecyclerView.isVisible =
            !state.isLoading && state.categories.isNotEmpty()
        binding.emptyStateContainer.isVisible = !state.isLoading && !hasEntries

        binding.totalEntriesValue.text = state.totalEntries.toString()
        binding.totalCostValue.text = currencyFormat.format(state.totalCost)
        binding.averageCostValue.text = currencyFormat.format(state.averageCost)
        categoryAdapter.submitList(state.categories)

        state.errorMessage?.let { message ->
            Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
        }
    }
}
