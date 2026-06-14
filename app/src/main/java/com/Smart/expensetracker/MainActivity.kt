package com.Smart.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.Smart.expensetracker.presentation.auth.AuthViewModel
import com.Smart.expensetracker.presentation.navigation.NavGraph
import com.Smart.expensetracker.presentation.navigation.Screen
import com.Smart.expensetracker.ui.theme.SmartExpenseTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartExpenseTrackerTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = hiltViewModel()
                val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

                val startDestination = if (isLoggedIn) Screen.Dashboard.route
                else Screen.Login.route

                NavGraph(
                    navController = navController,
                    startDestination = startDestination
                )
            }
        }
    }
}