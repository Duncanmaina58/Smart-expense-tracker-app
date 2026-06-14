package com.Smart.expensetracker.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.Smart.expensetracker.data.local.entity.Expense
import com.Smart.expensetracker.presentation.components.SummaryCard
import com.Smart.expensetracker.util.DateUtils
import com.Smart.expensetracker.util.InsightSeverity
import com.Smart.expensetracker.util.SpendingInsight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToAddExpense: () -> Unit,
    onNavigateToCharts: () -> Unit,
    onNavigateToBudget: () -> Unit,
    onLogout: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Hello, ${uiState.userName} 👋",
                            fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Your financial overview",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToAddExpense,
                    icon = { Icon(Icons.Default.Add, null) },
                    label = { Text("Add") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToCharts,
                    icon = { Icon(Icons.Default.BarChart, null) },
                    label = { Text("Charts") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToBudget,
                    icon = { Icon(Icons.Default.AccountBalanceWallet, null) },
                    label = { Text("Budget") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddExpense,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense",
                    tint = Color.White)
            }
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

                // Summary Cards
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryCard(
                            title = "Income",
                            amount = DateUtils.formatAmount(uiState.totalIncome),
                            color = Color(0xFF4CAF50),
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            title = "Expenses",
                            amount = DateUtils.formatAmount(uiState.totalExpenses),
                            color = Color(0xFFF44336),
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            title = "Balance",
                            amount = DateUtils.formatAmount(uiState.balance),
                            color = if (uiState.balance >= 0)
                                Color(0xFF2196F3) else Color(0xFFFF9800),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Smart Insights
                if (uiState.insights.isNotEmpty()) {
                    item {
                        Text("💡 Smart Insights",
                            fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    items(uiState.insights.take(3)) { insight ->
                        InsightCard(insight)
                    }
                }

                // Recent Transactions
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Transactions",
                            fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        TextButton(onClick = onNavigateToCharts) {
                            Text("See All")
                        }
                    }
                }

                if (uiState.recentExpenses.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("💸", fontSize = 48.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("No transactions yet",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Tap + to add your first expense",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(uiState.recentExpenses) { expense ->
                        ExpenseItem(
                            expense = expense,
                            categoryName = uiState.categories
                                .find { it.id == expense.categoryId }?.name ?: "Other",
                            categoryIcon = uiState.categories
                                .find { it.id == expense.categoryId }?.icon ?: "📦"
                        )
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun InsightCard(insight: SpendingInsight) {
    val bgColor = when (insight.severity) {
        InsightSeverity.CRITICAL -> Color(0xFFFFEBEE)
        InsightSeverity.WARNING -> Color(0xFFFFF8E1)
        InsightSeverity.INFO -> Color(0xFFE8F5E9)
    }
    val borderColor = when (insight.severity) {
        InsightSeverity.CRITICAL -> Color(0xFFF44336)
        InsightSeverity.WARNING -> Color(0xFFFF9800)
        InsightSeverity.INFO -> Color(0xFF4CAF50)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(insight.icon, fontSize = 24.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(insight.categoryName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(insight.suggestion, fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun ExpenseItem(expense: Expense, categoryName: String, categoryIcon: String) {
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(categoryIcon, fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(expense.title, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Text(categoryName, fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(DateUtils.formatDate(expense.date), fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(
                text = "${if (expense.isIncome) "+" else "-"}" +
                        DateUtils.formatAmount(expense.amount),
                color = if (expense.isIncome) Color(0xFF4CAF50) else Color(0xFFF44336),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}