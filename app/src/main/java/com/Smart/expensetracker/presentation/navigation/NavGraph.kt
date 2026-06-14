package com.Smart.expensetracker.presentation.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.Smart.expensetracker.presentation.auth.LoginScreen
import com.Smart.expensetracker.presentation.auth.RegisterScreen
import com.Smart.expensetracker.presentation.budget.BudgetScreen
import com.Smart.expensetracker.presentation.charts.ChartsScreen
import com.Smart.expensetracker.presentation.dashboard.DashboardScreen
import com.Smart.expensetracker.presentation.expense.AddExpenseScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object AddExpense : Screen("add_expense")
    object Charts : Screen("charts")
    object Budget : Screen("budget")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToAddExpense = { navController.navigate(Screen.AddExpense.route) },
                onNavigateToCharts = { navController.navigate(Screen.Charts.route) },
                onNavigateToBudget = { navController.navigate(Screen.Budget.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.AddExpense.route) {
            AddExpenseScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Charts.route) {
            ChartsScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Budget.route) {
            BudgetScreen(onBack = { navController.popBackStack() })
        }
    }
}