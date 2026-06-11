package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.BudgetDatabase
import com.example.data.repository.BudgetRepository
import com.example.ui.screens.BudgetDashboardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.BudgetViewModel
import com.example.ui.viewmodel.BudgetViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize local Room Database and Repository
        val database = BudgetDatabase.getDatabase(applicationContext)
        val repository = BudgetRepository(
            transactionDao = database.transactionDao(),
            categoryBudgetDao = database.categoryBudgetDao()
        )

        // Instantiate ViewModel with proper Provider Factory
        val viewModel = ViewModelProvider(
            this,
            BudgetViewModelFactory(repository)
        )[BudgetViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    BudgetDashboardScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
