package com.example.maintenancelog.ui.stats

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.maintenancelog.R
import com.example.maintenancelog.databinding.ItemCategoryStatsBinding
import java.text.NumberFormat
import kotlin.math.roundToInt

class CategoryStatsAdapter :
    ListAdapter<CategorySpending, CategoryStatsAdapter.CategoryViewHolder>(CategoryDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryStatsBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CategoryViewHolder(
        private val binding: ItemCategoryStatsBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance()
        private val percentFormat: NumberFormat = NumberFormat.getPercentInstance().apply {
            maximumFractionDigits = 1
        }

        fun bind(categorySpending: CategorySpending) {
            val context = binding.root.context
            binding.categoryName.text = categorySpending.category
            binding.categoryPercentage.text =
                percentFormat.format(categorySpending.percentageOfTotal / 100.0)
            binding.categoryCount.text = context.resources.getQuantityString(
                R.plurals.stats_category_entries,
                categorySpending.entryCount,
                categorySpending.entryCount
            )
            binding.categoryTotal.text = currencyFormat.format(categorySpending.totalCost)
            binding.categoryAverage.text = context.getString(
                R.string.stats_category_average,
                currencyFormat.format(categorySpending.averageCost)
            )
            binding.categoryProgress.setProgressCompat(
                categorySpending.percentageOfTotal.coerceIn(0.0, 100.0).roundToInt(),
                true
            )
        }
    }

    private object CategoryDiffCallback : DiffUtil.ItemCallback<CategorySpending>() {
        override fun areItemsTheSame(
            oldItem: CategorySpending,
            newItem: CategorySpending
        ): Boolean = oldItem.category == newItem.category

        override fun areContentsTheSame(
            oldItem: CategorySpending,
            newItem: CategorySpending
        ): Boolean = oldItem == newItem
    }
}
