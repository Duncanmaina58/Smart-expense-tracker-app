package com.Smart.expensetracker.data.local.dao

import androidx.room.*
import com.Smart.expensetracker.data.local.entity.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Update
    suspend fun updateExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY date DESC")
    fun getAllExpenses(userId: Int): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE userId = :userId AND isIncome = 0 ORDER BY date DESC")
    fun getExpenses(userId: Int): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE userId = :userId AND isIncome = 1 ORDER BY date DESC")
    fun getIncomes(userId: Int): Flow<List<Expense>>

    @Query("""
        SELECT * FROM expenses 
        WHERE userId = :userId 
        AND strftime('%m', date/1000, 'unixepoch') = :month
        AND strftime('%Y', date/1000, 'unixepoch') = :year
        ORDER BY date DESC
    """)
    fun getExpensesByMonth(userId: Int, month: String, year: String): Flow<List<Expense>>

    @Query("SELECT SUM(amount) FROM expenses WHERE userId = :userId AND isIncome = 0")
    fun getTotalExpenses(userId: Int): Flow<Double?>

    @Query("SELECT SUM(amount) FROM expenses WHERE userId = :userId AND isIncome = 1")
    fun getTotalIncome(userId: Int): Flow<Double?>

    @Query("""
        SELECT * FROM expenses 
        WHERE userId = :userId 
        AND categoryId = :categoryId 
        AND isIncome = 0
        AND strftime('%m', date/1000, 'unixepoch') = :month
        AND strftime('%Y', date/1000, 'unixepoch') = :year
    """)
    fun getExpensesByCategoryAndMonth(
        userId: Int, categoryId: Int, month: String, year: String
    ): Flow<List<Expense>>

    @Query("""
    SELECT SUM(amount) FROM expenses 
    WHERE userId = :userId 
    AND categoryId = :categoryId 
    AND isIncome = 0
    AND strftime('%m', date/1000, 'unixepoch') = :month
    AND strftime('%Y', date/1000, 'unixepoch') = :year
""")
    fun getSpentByCategory(
        userId: Int, categoryId: Int, month: String, year: String
    ): Flow<Double?>
}