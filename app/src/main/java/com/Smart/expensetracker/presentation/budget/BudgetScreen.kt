package com.Smart.expensetracker.presentation.budget

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.Smart.expensetracker.presentation.components.ExpenseTrackerButton
import com.Smart.expensetracker.presentation.components.ExpenseTrackerTextField
import com.Smart.expensetracker.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    onBack: () -> Unit,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Budget Manager") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Set Budget",
                    tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }
            item {
                Text("This Month's Budgets",
                    fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            if (uiState.budgetsWithSpending.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("💼", fontSize = 48.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("No budgets set",
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Tap + to set a category budget",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(uiState.budgetsWithSpending) { budgetItem ->
                    BudgetCard(
                        budgetWithSpending = budgetItem,
                        onDelete = { viewModel.deleteBudget(budgetItem.budget) }
                    )
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showDialog) {
        SetBudgetDialog(
            categories = uiState.categories,
            onDismiss = { showDialog = false },
            onConfirm = { categoryId, limit ->
                viewModel.setBudget(categoryId, limit)
                showDialog = false
            }
        )
    }
}

@Composable
fun BudgetCard(
    budgetWithSpending: BudgetWithSpending,
    onDelete: () -> Unit
) {
    val progress = (budgetWithSpending.spent / budgetWithSpending.budget.limitAmount)
        .toFloat().coerceIn(0f, 1f)
    val progressColor = when {
        progress >= 1f -> Color(0xFFF44336)
        progress >= 0.8f -> Color(0xFFFF9800)
        else -> Color(0xFF4CAF50)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(budgetWithSpending.category?.icon ?: "📦", fontSize = 24.sp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(budgetWithSpending.category?.name ?: "Unknown",
                            fontWeight = FontWeight.SemiBold)
                        if (budgetWithSpending.isExceeded) {
                            Text("⚠️ Budget exceeded!",
                                fontSize = 11.sp, color = Color(0xFFF44336))
                        }
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Spent: ${DateUtils.formatAmount(budgetWithSpending.spent)}",
                    fontSize = 13.sp)
                Text("Limit: ${DateUtils.formatAmount(budgetWithSpending.budget.limitAmount)}",
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${(progress * 100).toInt()}% used",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetBudgetDialog(
    categories: List<com.Smart.expensetracker.data.local.entity.Category>,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var selectedCategoryId by remember {
        mutableStateOf(categories.firstOrNull()?.id ?: 1)
    }
    var limit by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Budget") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select Category", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                categories.forEach { category ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedCategoryId == category.id,
                            onClick = { selectedCategoryId = category.id }
                        )
                        Text("${category.icon} ${category.name}", fontSize = 14.sp)
                    }
                }
                ExpenseTrackerTextField(
                    value = limit,
                    onValueChange = { limit = it },
                    label = "Monthly Limit (KES)",
                    keyboardType = KeyboardType.Decimal
                )
            }
        },
        confirmButton = {
            ExpenseTrackerButton(
                text = "Set Budget",
                onClick = { onConfirm(selectedCategoryId, limit) },
                modifier = Modifier.width(140.dp)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}