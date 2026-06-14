package com.Smart.expensetracker.presentation.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.Smart.expensetracker.presentation.components.ErrorMessage
import com.Smart.expensetracker.presentation.components.ExpenseTrackerButton
import com.Smart.expensetracker.presentation.components.ExpenseTrackerTextField

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) onRegisterSuccess()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("📊", fontSize = 56.sp)
        Spacer(Modifier.height(8.dp))
        Text("Create Account", fontSize = 24.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary)
        Text("Start tracking your expenses", fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(32.dp))

        ExpenseTrackerTextField(value = name, onValueChange = { name = it }, label = "Full Name")
        Spacer(Modifier.height(12.dp))
        ExpenseTrackerTextField(value = email, onValueChange = { email = it },
            label = "Email", keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(12.dp))
        ExpenseTrackerTextField(value = password, onValueChange = { password = it },
            label = "Password", isPassword = true)
        Spacer(Modifier.height(12.dp))
        ExpenseTrackerTextField(value = confirm, onValueChange = { confirm = it },
            label = "Confirm Password", isPassword = true)
        Spacer(Modifier.height(8.dp))

        if (uiState.error != null) {
            ErrorMessage(uiState.error!!)
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(16.dp))
        ExpenseTrackerButton(
            text = "Create Account",
            onClick = { viewModel.register(name, email, password, confirm) },
            isLoading = uiState.isLoading
        )
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onNavigateToLogin) {
            Text("Already have an account? Login")
        }
    }
}