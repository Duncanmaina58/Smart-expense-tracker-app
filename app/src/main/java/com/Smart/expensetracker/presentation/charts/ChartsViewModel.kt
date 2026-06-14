package com.Smart.expensetracker.presentation.charts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Smart.expensetracker.data.local.entity.Category
import com.Smart.expensetracker.data.local.entity.Expense
import com.Smart.expensetracker.data.preferences.UserPreferences
import com.Smart.expensetracker.data.repository.ExpenseRepository
import com.Smart.expensetracker.util.SmartAnalyser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategorySpending(
    val category: Category,
    val amount: Double,
    val percentage: Float
)

data class ChartsUiState(
    val categorySpending: List<CategorySpending> = emptyList(),
    val monthlyTrend: Map<String, Double> = emptyMap(),
    val allExpenses: List<Expense> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class ChartsViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChartsUiState())
    val uiState: StateFlow<ChartsUiState> = _uiState.asStateFlow()

    init { loadCharts() }

    private fun loadCharts() {
        viewModelScope.launch {
            userPreferences.userId.collect { userId ->
                if (userId == -1) return@collect
                combine(
                    expenseRepository.getAllExpenses(userId),
                    expenseRepository.getAllCategories()
                ) { expenses, categories ->
                    val categoryMap = categories.associateBy { it.id }
                    val onlyExpenses = expenses.filter { !it.isIncome }
                    val total = onlyExpenses.sumOf { it.amount }

                    val categorySpending = onlyExpenses
                        .groupBy { it.categoryId }
                        .mapNotNull { (catId, items) ->
                            val cat = categoryMap[catId] ?: return@mapNotNull null
                            val amount = items.sumOf { it.amount }
                            CategorySpending(
                                category = cat,
                                amount = amount,
                                percentage = if (total > 0) (amount / total * 100).toFloat() else 0f
                            )
                        }
                        .sortedByDescending { it.amount }

                    val trend = SmartAnalyser.getMonthlySummary(expenses)

                    _uiState.update {
                        it.copy(
                            categorySpending = categorySpending,
                            monthlyTrend = trend,
                            allExpenses = expenses,
                            isLoading = false
                        )
                    }
                }.collect()
            }
        }
    }
}
