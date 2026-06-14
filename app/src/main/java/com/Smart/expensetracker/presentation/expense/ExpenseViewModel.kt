package com.Smart.expensetracker.presentation.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Smart.expensetracker.data.local.entity.Category
import com.Smart.expensetracker.data.local.entity.Expense
import com.Smart.expensetracker.data.preferences.UserPreferences
import com.Smart.expensetracker.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    val userId: StateFlow<Int> = userPreferences.userId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), -1)

    init {
        viewModelScope.launch {
            combine(
                userPreferences.userId.flatMapLatest { id ->
                    if (id == -1) flowOf(emptyList())
                    else expenseRepository.getAllExpenses(id)
                },
                expenseRepository.getAllCategories()
            ) { expenses, categories ->
                _uiState.update {
                    it.copy(expenses = expenses, categories = categories, isLoading = false)
                }
            }.collect()
        }
    }

    fun addExpense(
        title: String,
        amount: String,
        categoryId: Int,
        note: String,
        isIncome: Boolean,
        date: Long
    ) {
        val amountDouble = amount.toDoubleOrNull()
        if (title.isBlank() || amountDouble == null || amountDouble <= 0) {
            _uiState.update { it.copy(error = "Please enter valid title and amount") }
            return
        }
        viewModelScope.launch {
            val uid = userPreferences.userId.first()
            expenseRepository.addExpense(
                Expense(
                    userId = uid,
                    categoryId = categoryId,
                    title = title.trim(),
                    amount = amountDouble,
                    note = note.trim(),
                    isIncome = isIncome,
                    date = date
                )
            )
            _uiState.update { it.copy(isSaved = true) }
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { expenseRepository.deleteExpense(expense) }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
    fun resetSaved() = _uiState.update { it.copy(isSaved = false) }
}