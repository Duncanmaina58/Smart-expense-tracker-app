package com.Smart.expensetracker.util

import com.Smart.expensetracker.data.local.entity.Expense
import com.Smart.expensetracker.data.local.entity.Category

data class SpendingInsight(
    val categoryName: String,
    val icon: String,
    val totalSpent: Double,
    val suggestion: String,
    val severity: InsightSeverity
)

enum class InsightSeverity { INFO, WARNING, CRITICAL }

object SmartAnalyser {

    fun analyse(
        expenses: List<Expense>,
        categories: List<Category>
    ): List<SpendingInsight> {
        val insights = mutableListOf<SpendingInsight>()
        val categoryMap = categories.associateBy { it.id }

        // Group spending by category
        val spendingByCategory = expenses
            .filter { !it.isIncome }
            .groupBy { it.categoryId }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        val totalSpending = spendingByCategory.values.sum()
        if (totalSpending == 0.0) return emptyList()

        spendingByCategory.forEach { (categoryId, amount) ->
            val category = categoryMap[categoryId] ?: return@forEach
            val percentage = (amount / totalSpending) * 100

            val (suggestion, severity) = when {
                category.name == "Food" && percentage > 40 ->
                    "Food spending is ${percentage.toInt()}% of total. Consider meal prepping to save." to InsightSeverity.WARNING

                category.name == "Entertainment" && percentage > 20 ->
                    "Entertainment at ${percentage.toInt()}% of budget. Look for free alternatives." to InsightSeverity.WARNING

                category.name == "Transport" && percentage > 25 ->
                    "Transport costs are high. Consider carpooling or public transport." to InsightSeverity.INFO

                category.name == "Shopping" && percentage > 30 ->
                    "Shopping is ${percentage.toInt()}% of spending. Try a 48-hour rule before buying." to InsightSeverity.CRITICAL

                percentage > 35 ->
                    "${category.name} spending is unusually high at ${percentage.toInt()}%." to InsightSeverity.WARNING

                else ->
                    "${category.name} spending looks reasonable at ${percentage.toInt()}%." to InsightSeverity.INFO
            }

            insights.add(
                SpendingInsight(
                    categoryName = category.name,
                    icon = category.icon,
                    totalSpent = amount,
                    suggestion = suggestion,
                    severity = severity
                )
            )
        }

        return insights.sortedByDescending { it.severity.ordinal }
    }

    fun getTopSpendingCategory(
        expenses: List<Expense>,
        categories: List<Category>
    ): Category? {
        val categoryMap = categories.associateBy { it.id }
        return expenses
            .filter { !it.isIncome }
            .groupBy { it.categoryId }
            .maxByOrNull { it.value.sumOf { e -> e.amount } }
            ?.key
            ?.let { categoryMap[it] }
    }

    fun getMonthlySummary(expenses: List<Expense>): Map<String, Double> {
        return expenses
            .filter { !it.isIncome }
            .groupBy {
                val cal = java.util.Calendar.getInstance()
                cal.timeInMillis = it.date
                "${cal.get(java.util.Calendar.MONTH) + 1}/${cal.get(java.util.Calendar.YEAR)}"
            }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
    }
}