package com.Smart.expensetracker.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Smart.expensetracker.data.local.entity.Category
import com.Smart.expensetracker.data.local.entity.Expense
import com.Smart.expensetracker.data.preferences.UserPreferences
import com.Smart.expensetracker.data.repository.ExpenseRepository
import com.Smart.expensetracker.util.DateUtils
import com.Smart.expensetracker.util.SmartAnalyser
import com.Smart.expensetracker.util.SpendingInsight
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val userName: String = "",
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val balance: Double = 0.0,
    val recentExpenses: List<Expense> = emptyList(),
    val categories: List<Category> = emptyList(),
    val insights: List<SpendingInsight> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            userPreferences.userId.collect { userId ->
                if (userId == -1) return@collect

                // Seed categories on first load
                expenseRepository.seedCategories()

                val month = DateUtils.currentMonth()
                val year = DateUtils.currentYear()

                combine(
                    expenseRepository.getTotalIncome(userId),
                    expenseRepository.getTotalExpenses(userId),
                    expenseRepository.getExpensesByMonth(userId, month, year),
                    expenseRepository.getAllCategories(),
                    userPreferences.userName
                ) { income, expenses, monthlyExpenses, categories, name ->
                    val insights = SmartAnalyser.analyse(monthlyExpenses, categories)
                    DashboardUiState(
                        userName = name,
                        totalIncome = income ?: 0.0,
                        totalExpenses = expenses ?: 0.0,
                        balance = (income ?: 0.0) - (expenses ?: 0.0),
                        recentExpenses = monthlyExpenses.take(5),
                        categories = categories,
                        insights = insights,
                        isLoading = false
                    )
                }.collect { state ->
                    _uiState.value = state
                }
            }
        }
    }
}