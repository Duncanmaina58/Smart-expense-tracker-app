package com.Smart.expensetracker.data.repository

import com.Smart.expensetracker.data.local.dao.CategoryDao
import com.Smart.expensetracker.data.local.dao.ExpenseDao
import com.Smart.expensetracker.data.local.entity.Category
import com.Smart.expensetracker.data.local.entity.Expense
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao
) {
    fun getAllExpenses(userId: Int): Flow<List<Expense>> =
        expenseDao.getAllExpenses(userId)

    fun getExpenses(userId: Int): Flow<List<Expense>> =
        expenseDao.getExpenses(userId)

    fun getIncomes(userId: Int): Flow<List<Expense>> =
        expenseDao.getIncomes(userId)

    fun getExpensesByMonth(userId: Int, month: String, year: String): Flow<List<Expense>> =
        expenseDao.getExpensesByMonth(userId, month, year)

    fun getTotalExpenses(userId: Int): Flow<Double?> =
        expenseDao.getTotalExpenses(userId)

    fun getTotalIncome(userId: Int): Flow<Double?> =
        expenseDao.getTotalIncome(userId)

    fun getSpentByCategory(
        userId: Int, categoryId: Int, month: String, year: String
    ): Flow<Double?> = expenseDao.getSpentByCategory(userId, categoryId, month, year)

    fun getAllCategories(): Flow<List<Category>> =
        categoryDao.getAllCategories()

    suspend fun getCategoryById(id: Int): Category? =
        categoryDao.getCategoryById(id)

    suspend fun addExpense(expense: Expense) =
        expenseDao.insertExpense(expense)

    suspend fun updateExpense(expense: Expense) =
        expenseDao.updateExpense(expense)

    suspend fun deleteExpense(expense: Expense) =
        expenseDao.deleteExpense(expense)

    suspend fun seedCategories() {
        val defaults = listOf(
            Category(id = 1, name = "Food", icon = "🍔", color = "#FF5722"),
            Category(id = 2, name = "Transport", icon = "🚗", color = "#2196F3"),
            Category(id = 3, name = "Bills", icon = "💡", color = "#FF9800"),
            Category(id = 4, name = "Entertainment", icon = "🎬", color = "#9C27B0"),
            Category(id = 5, name = "Shopping", icon = "🛍️", color = "#E91E63"),
            Category(id = 6, name = "Health", icon = "💊", color = "#4CAF50"),
            Category(id = 7, name = "Education", icon = "📚", color = "#00BCD4"),
            Category(id = 8, name = "Other", icon = "📦", color = "#607D8B")
        )
        categoryDao.insertAll(defaults)
    }
}