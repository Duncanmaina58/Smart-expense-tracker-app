package com.Smart.expensetracker.presentation.expense

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.Smart.expensetracker.data.local.entity.Category
import com.Smart.expensetracker.presentation.components.ErrorMessage
import com.Smart.expensetracker.presentation.components.ExpenseTrackerButton
import com.Smart.expensetracker.presentation.components.ExpenseTrackerTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    onBack: () -> Unit,
    viewModel: ExpenseViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }
    var selectedCategoryId by remember { mutableStateOf(1) }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            viewModel.resetSaved()
            onBack()
        }
    }

    LaunchedEffect(uiState.categories) {
        if (uiState.categories.isNotEmpty() && selectedCategoryId == 1) {
            selectedCategoryId = uiState.categories.first().id
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Transaction") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // Income / Expense Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !isIncome,
                    onClick = { isIncome = false },
                    label = { Text("💸 Expense") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = isIncome,
                    onClick = { isIncome = true },
                    label = { Text("💰 Income") },
                    modifier = Modifier.weight(1f)
                )
            }

            ExpenseTrackerTextField(
                value = title,
                onValueChange = { title = it },
                label = "Title"
            )

            ExpenseTrackerTextField(
                value = amount,
                onValueChange = { amount = it },
                label = "Amount (KES)",
                keyboardType = KeyboardType.Decimal
            )

            // Category Selector
            if (!isIncome) {
                Text("Category", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.categories) { category ->
                        CategoryChip(
                            category = category,
                            isSelected = selectedCategoryId == category.id,
                            onClick = { selectedCategoryId = category.id }
                        )
                    }
                }
            }

            ExpenseTrackerTextField(
                value = note,
                onValueChange = { note = it },
                label = "Note (optional)"
            )

            if (uiState.error != null) {
                ErrorMessage(uiState.error!!)
            }

            ExpenseTrackerButton(
                text = if (isIncome) "Add Income" else "Add Expense",
                onClick = {
                    viewModel.addExpense(
                        title = title,
                        amount = amount,
                        categoryId = if (isIncome) 8 else selectedCategoryId,
                        note = note,
                        isIncome = isIncome,
                        date = System.currentTimeMillis()
                    )
                },
                isLoading = uiState.isLoading
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun CategoryChip(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(category.icon, fontSize = 14.sp)
                Text(category.name, fontSize = 13.sp)
            }
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
        )
    )
}