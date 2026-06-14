package com.Smart.expensetracker.presentation.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.Smart.expensetracker.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartsScreen(
    onBack: () -> Unit,
    viewModel: ChartsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Spending Charts") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }

                // Spending by Category
                item {
                    Text("Spending by Category",
                        fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                if (uiState.categorySpending.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("📊", fontSize = 48.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("No spending data yet",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(uiState.categorySpending) { item ->
                        CategorySpendingBar(item)
                    }
                }

                // Monthly Trend
                if (uiState.monthlyTrend.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text("Monthly Trend",
                            fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                val maxAmount = uiState.monthlyTrend.values.maxOrNull() ?: 1.0
                                uiState.monthlyTrend.entries
                                    .sortedBy { it.key }
                                    .takeLast(6)
                                    .forEach { (month, amount) ->
                                        MonthlyTrendBar(
                                            month = month,
                                            amount = amount,
                                            maxAmount = maxAmount
                                        )
                                        Spacer(Modifier.height(8.dp))
                                    }
                            }
                        }
                    }
                }

                // All Transactions
                item {
                    Text("All Transactions",
                        fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                items(uiState.allExpenses) { expense ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(expense.title, fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp)
                                Text(DateUtils.formatDate(expense.date),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                "${if (expense.isIncome) "+" else "-"}" +
                                        DateUtils.formatAmount(expense.amount),
                                color = if (expense.isIncome) Color(0xFF4CAF50)
                                else Color(0xFFF44336),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
fun CategorySpendingBar(item: CategorySpending) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.category.icon, fontSize = 20.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(item.category.name, fontWeight = FontWeight.Medium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(DateUtils.formatAmount(item.amount),
                        fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${item.percentage.toInt()}%",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { item.percentage / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = try {
                    Color(android.graphics.Color.parseColor(item.category.color))
                } catch (e: Exception) {
                    MaterialTheme.colorScheme.primary
                }
            )
        }
    }
}

@Composable
fun MonthlyTrendBar(month: String, amount: Double, maxAmount: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(month, modifier = Modifier.width(60.dp),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((amount / maxAmount).toFloat())
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(DateUtils.formatAmount(amount),
            fontSize = 11.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.width(80.dp))
    }
}
