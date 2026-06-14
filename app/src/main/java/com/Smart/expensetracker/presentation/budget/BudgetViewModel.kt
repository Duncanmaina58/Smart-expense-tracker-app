package com.Smart.expensetracker.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Smart.expensetracker.data.local.entity.Budget
import com.Smart.expensetracker.data.local.entity.Category
import com.Smart.expensetracker.data.preferences.UserPreferences
import com.Smart.expensetracker.data.repository.BudgetRepository
import com.Smart.expensetracker.data.repository.ExpenseRepository
import com.Smart.expensetracker.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BudgetWithSpending(
    val budget: Budget,
    val category: Category?,
    val spent: Double,
    val isExceeded: Boolean
)

data class BudgetUiState(
    val budgetsWithSpending: List<BudgetWithSpending> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isSaved: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val expenseRepository: ExpenseRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    private val month = DateUtils.currentMonth().toInt()
    private val year = DateUtils.currentYear().toInt()

    init { loadBudgets() }

    private fun loadBudgets() {
        viewModelScope.launch {
            userPreferences.userId.collect { userId ->
                if (userId == -1) return@collect
                combine(
                    budgetRepository.getBudgetsByMonth(userId, month, year),
                    expenseRepository.getAllCategories()
                ) { budgets, categories ->
                    val categoryMap = categories.associateBy { it.id }
                    val budgetsWithSpending = budgets.map { budget ->
                        val spent = expenseRepository.getSpentByCategory(
                            userId, budget.categoryId,
                            month.toString().padStart(2, '0'),
                            year.toString()
                        ).first() ?: 0.0
                        BudgetWithSpending(
                            budget = budget,
                            category = categoryMap[budget.categoryId],
                            spent = spent,
                            isExceeded = spent >= budget.limitAmount
                        )
                    }
                    _uiState.update {
                        it.copy(
                            budgetsWithSpending = budgetsWithSpending,
                            categories = categories,
                            isLoading = false
                        )
                    }
                }.collect()
            }
        }
    }

    fun setBudget(categoryId: Int, limit: String) {
        val limitDouble = limit.toDoubleOrNull() ?: return
        viewModelScope.launch {
            val userId = userPreferences.userId.first()
            budgetRepository.setBudget(
                Budget(
                    userId = userId,
                    categoryId = categoryId,
                    limitAmount = limitDouble,
                    month = month,
                    year = year
                )
            )
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch { budgetRepository.deleteBudget(budget) }
    }

    fun resetSaved() = _uiState.update { it.copy(isSaved = false) }
}