package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CategoryBudget
import com.example.data.model.Transaction
import com.example.data.repository.BudgetRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class BudgetViewModel(private val repository: BudgetRepository) : ViewModel() {

    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH) + 1) // 1-indexed (1-12)
    val selectedMonth: StateFlow<Int> = _selectedMonth.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedDefaultCategoryBudgetsIfEmpty()
        }
    }

    // Combine transactions and filter by selected year and month
    val monthlyTransactions: StateFlow<List<Transaction>> = combine(
        repository.allTransactions,
        _selectedYear,
        _selectedMonth
    ) { txList, year, month ->
        txList.filter { tx ->
            val cal = Calendar.getInstance()
            cal.timeInMillis = tx.date
            val txYear = cal.get(Calendar.YEAR)
            val txMonth = cal.get(Calendar.MONTH) + 1
            txYear == year && txMonth == month
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Category budgets
    val categoryBudgets: StateFlow<List<CategoryBudget>> = repository.allCategoryBudgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Financial summaries computed reactively
    val totalIncome: StateFlow<Double> = monthlyTransactions.map { list ->
        list.filter { it.type == "INCOME" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpense: StateFlow<Double> = monthlyTransactions.map { list ->
        list.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun changeMonth(increment: Int) {
        viewModelScope.launch {
            val currentM = _selectedMonth.value
            val currentY = _selectedYear.value
            var newM = currentM + increment
            var newY = currentY
            if (newM > 12) {
                newM = 1
                newY += 1
            } else if (newM < 1) {
                newM = 12
                newY -= 1
            }
            _selectedMonth.value = newM
            _selectedYear.value = newY
        }
    }

    fun selectMonth(month: Int, year: Int) {
        _selectedMonth.value = month
        _selectedYear.value = year
    }

    fun addTransaction(title: String, amount: Double, type: String, category: String, date: Long, notes: String = "") {
        viewModelScope.launch {
            repository.insertTransaction(
                Transaction(
                    title = title,
                    amount = amount,
                    type = type,
                    category = category,
                    date = date,
                    notes = notes
                )
            )
        }
    }

    fun deleteTransactionById(id: Int) {
        viewModelScope.launch {
            repository.deleteTransactionById(id)
        }
    }

    fun updateCategoryBudget(category: String, limit: Double) {
        viewModelScope.launch {
            repository.insertCategoryBudget(CategoryBudget(category, limit))
        }
    }

    fun deleteCategoryBudgetByName(category: String) {
        viewModelScope.launch {
            repository.deleteCategoryBudgetByName(category)
        }
    }
}

class BudgetViewModelFactory(private val repository: BudgetRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BudgetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BudgetViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
