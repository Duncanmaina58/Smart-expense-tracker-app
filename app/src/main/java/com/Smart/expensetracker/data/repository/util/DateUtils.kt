package com.Smart.expensetracker.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    fun currentMonth(): String = SimpleDateFormat("MM", Locale.getDefault()).format(Date())
    fun currentYear(): String = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
    fun formatDate(timestamp: Long): String =
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
    fun formatAmount(amount: Double): String = "KES %.2f".format(amount)
}
