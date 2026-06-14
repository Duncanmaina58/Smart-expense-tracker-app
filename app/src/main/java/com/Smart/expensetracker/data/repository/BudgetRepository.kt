package com.Smart.expensetracker.data.repository

import com.Smart.expensetracker.data.local.dao.BudgetDao
import com.Smart.expensetracker.data.local.entity.Budget
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao
) {
    fun getBudgetsByMonth(userId: Int, month: Int, year: Int): Flow<List<Budget>> =
        budgetDao.getBudgetsByMonth(userId, month, year)

    suspend fun getBudgetForCategory(
        userId: Int, categoryId: Int, month: Int, year: Int
    ): Budget? = budgetDao.getBudgetForCategory(userId, categoryId, month, year)

    suspend fun setBudget(budget: Budget) =
        budgetDao.insertBudget(budget)

    suspend fun updateBudget(budget: Budget) =
        budgetDao.updateBudget(budget)

    suspend fun deleteBudget(budget: Budget) =
        budgetDao.deleteBudget(budget)
}