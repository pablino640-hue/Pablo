package com.example.data.repository

import com.example.data.local.CategoryBudgetDao
import com.example.data.local.TransactionDao
import com.example.data.model.CategoryBudget
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class BudgetRepository(
    private val transactionDao: TransactionDao,
    private val categoryBudgetDao: CategoryBudgetDao
) {
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()
    val allCategoryBudgets: Flow<List<CategoryBudget>> = categoryBudgetDao.getAllCategoryBudgets()

    fun getTransactionsBetween(start: Long, end: Long): Flow<List<Transaction>> {
        return transactionDao.getTransactionsBetween(start, end)
    }

    suspend fun insertTransaction(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Int) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun insertCategoryBudget(categoryBudget: CategoryBudget) {
        categoryBudgetDao.insertCategoryBudget(categoryBudget)
    }

    suspend fun deleteCategoryBudgetByName(category: String) {
        categoryBudgetDao.deleteCategoryBudgetByName(category)
    }

    suspend fun seedDefaultCategoryBudgetsIfEmpty() {
        // Run first check
        val currentBudgets = categoryBudgetDao.getAllCategoryBudgets().first()
        if (currentBudgets.isEmpty()) {
            val defaults = listOf(
                CategoryBudget("Alimentation", 300.0),
                CategoryBudget("Logement", 800.0),
                CategoryBudget("Transport", 150.0),
                CategoryBudget("Loisirs", 200.0),
                CategoryBudget("Factures", 150.0),
                CategoryBudget("Divers", 100.0)
            )
            categoryBudgetDao.insertAllCategoryBudgets(defaults)
        }
    }
}
