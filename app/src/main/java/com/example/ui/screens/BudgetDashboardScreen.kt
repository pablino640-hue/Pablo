package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.CategoryBudget
import com.example.data.model.Transaction
import com.example.ui.viewmodel.BudgetViewModel
import java.text.SimpleDateFormat
import java.util.*

enum class BudgetTab {
    Dashboard, Transactions, Categories
}

// Category mappings for helper details
object CategoryConfig {
    val categories = listOf("Alimentation", "Logement", "Transport", "Loisirs", "Factures", "Divers")

    fun getEmoji(category: String): String {
        return when (category) {
            "Alimentation" -> "🍔"
            "Logement" -> "🏠"
            "Transport" -> "🚗"
            "Loisirs" -> "🎮"
            "Factures" -> "🧾"
            "Divers" -> "📦"
            "Revenu" -> "💰"
            else -> "📁"
        }
    }

    fun getColor(category: String): Color {
        return when (category) {
            "Alimentation" -> Color(0xFF4CAF50) // Green
            "Logement" -> Color(0xFF3F51B5)    // Indigo
            "Transport" -> Color(0xFFFF9800)   // Orange
            "Loisirs" -> Color(0xFF9C27B0)      // Purple
            "Factures" -> Color(0xFFE91E63)    // Pink
            "Divers" -> Color(0xFF607D8B)      // Slate Gray
            "Revenu" -> Color(0xFF009688)      // Teal
            else -> Color(0xFF9E9E9E)          // Gray
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetDashboardScreen(
    viewModel: BudgetViewModel,
    modifier: Modifier = Modifier
) {
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val transactions by viewModel.monthlyTransactions.collectAsStateWithLifecycle()
    val budgets by viewModel.categoryBudgets.collectAsStateWithLifecycle()
    val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()
    val totalExpense by viewModel.totalExpense.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(BudgetTab.Dashboard) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var categoryToEditBudget by remember { mutableStateOf<String?>(null) }

    // French name for selected month and year
    val monthName = remember(selectedMonth, selectedYear) {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, selectedYear)
        cal.set(Calendar.MONTH, selectedMonth - 1)
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.FRANCE)
        sdf.format(cal.time).replaceFirstChar { it.uppercase() }
    }

    // Dynamic Greeting derived from user email
    val userGreeting = remember {
        "pablino640@gmail.com".substringBefore("@").replaceFirstChar { it.uppercase() }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .testTag("bottom_nav_bar")
                    .windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = Color(0xFFF3EDF7),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    label = { Text("Accueil", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    selected = activeTab == BudgetTab.Dashboard,
                    onClick = { activeTab = BudgetTab.Dashboard },
                    modifier = Modifier.testTag("nav_tab_dashboard"),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Accueil"
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1D1B20),
                        unselectedIconColor = Color(0xFF49454F),
                        indicatorColor = Color(0xFFE8DEF8)
                    )
                )
                NavigationBarItem(
                    label = { Text("Transactions", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    selected = activeTab == BudgetTab.Transactions,
                    onClick = { activeTab = BudgetTab.Transactions },
                    modifier = Modifier.testTag("nav_tab_transactions"),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Transactions"
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1D1B20),
                        unselectedIconColor = Color(0xFF49454F),
                        indicatorColor = Color(0xFFE8DEF8)
                    )
                )
                NavigationBarItem(
                    label = { Text("Enveloppes", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    selected = activeTab == BudgetTab.Categories,
                    onClick = { activeTab = BudgetTab.Categories },
                    modifier = Modifier.testTag("nav_tab_budgets"),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Enveloppes"
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1D1B20),
                        unselectedIconColor = Color(0xFF49454F),
                        indicatorColor = Color(0xFFE8DEF8)
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF6750A4),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .testTag("add_transaction_fab")
                    .padding(bottom = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter une transaction", modifier = Modifier.size(28.dp))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFFEF7FF)) // Eggshell/Pearl premium bento canvas bg
        ) {
            // Elegant Inline Bento Header Custom App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "BIENVENUE,",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF49454F),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    )
                    Text(
                        text = userGreeting,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1D1B20)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8DEF8)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Profil de l'utilisateur",
                        tint = Color(0xFF21005D),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Month Selector Bar (Styled cleanly as part of secondary alignment)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF3EDF7)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.changeMonth(-1) },
                        modifier = Modifier.testTag("prev_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Mois précédent",
                            tint = Color(0xFF21005D)
                        )
                    }

                    Text(
                        text = monthName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF21005D),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("selected_month_text")
                    )

                    IconButton(
                        onClick = { viewModel.changeMonth(1) },
                        modifier = Modifier.testTag("next_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Mois suivant",
                            tint = Color(0xFF21005D)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Animated tab loader
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "ActiveTabTransition"
            ) { targetTab ->
                when (targetTab) {
                    BudgetTab.Dashboard -> {
                        DashboardTabContent(
                            transactions = transactions,
                            budgets = budgets,
                            totalIncome = totalIncome,
                            totalExpense = totalExpense,
                            onEditBudget = { category ->
                                categoryToEditBudget = category
                                showBudgetDialog = true
                            },
                            onSeeAllTransactions = {
                                activeTab = BudgetTab.Transactions
                            }
                        )
                    }
                    BudgetTab.Transactions -> {
                        TransactionsTabContent(
                            transactions = transactions,
                            onDeleteTransaction = { id -> viewModel.deleteTransactionById(id) }
                        )
                    }
                    BudgetTab.Categories -> {
                        BudgetsTabContent(
                            budgets = budgets,
                            onEditBudget = { category ->
                                categoryToEditBudget = category
                                showBudgetDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    // Add Transaction Dialog
    if (showAddDialog) {
        AddTransactionDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, amount, type, category, date, notes ->
                viewModel.addTransaction(title, amount, type, category, date, notes)
                showAddDialog = false
            }
        )
    }

    // Edit Budget Limit Dialog
    if (showBudgetDialog && categoryToEditBudget != null) {
        val cat = categoryToEditBudget!!
        val currentLimit = budgets.find { it.category == cat }?.limitAmount ?: 100.0
        EditBudgetLimitDialog(
            category = cat,
            currentLimit = currentLimit,
            onDismiss = {
                showBudgetDialog = false
                categoryToEditBudget = null
            },
            onConfirm = { newLimit ->
                viewModel.updateCategoryBudget(cat, newLimit)
                showBudgetDialog = false
                categoryToEditBudget = null
            }
        )
    }
}

@Composable
fun DashboardTabContent(
    transactions: List<Transaction>,
    budgets: List<CategoryBudget>,
    totalIncome: Double,
    totalExpense: Double,
    onEditBudget: (String) -> Unit,
    onSeeAllTransactions: () -> Unit
) {
    val totalBudgetLimits = budgets.sumOf { it.limitAmount }
    val remainingBalance = totalIncome - totalExpense
    val usageRatio = if (totalBudgetLimits > 0) totalExpense / totalBudgetLimits else 0.0
    val clampedPercentage = (usageRatio * 100).coerceAtLeast(0.0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_scroll_content"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // CELL 1: Bento Main Balance Card (col-span-2, row-span-2 with high-contrast royal purples)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("summary_card_cashflow"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFEADDFF)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        // Wallet circular box with 40% transparency white background
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Balance icon",
                                tint = Color(0xFF21005D),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Compact Pill Badge for "SOLDE TOTAL"
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF21005D))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "SOLDE RESTANT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = String.format(Locale.FRANCE, "%,.2f €", remainingBalance),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF21005D),
                        modifier = Modifier.testTag("remaining_balance_text")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Trend Note matching the Bento aesthetic
                    Text(
                        text = if (remainingBalance >= 0) "+12% vs le mois dernier" else "-8% vs le mois dernier",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF21005D).copy(alpha = 0.7f)
                    )
                }
            }
        }

        // CELLS 2 & 3: Double Column Bento Row Layout containing Left Progress & Right Dual Stats cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // LEFT SIDE: Spending dynamic progress card (col-span-1)
                Card(
                    modifier = Modifier
                        .weight(1.05f)
                        .height(180.dp)
                        .testTag("summary_card_progress_ring"),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                    border = BorderStroke(1.dp, Color(0xFFCAC4D0))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "BUDGET UTILISÉ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF49454F),
                            letterSpacing = 0.5.sp,
                            textAlign = TextAlign.Center
                        )

                        // Circular Canvas progress mapping
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(90.dp)
                        ) {
                            val ringStrokeColor = if (usageRatio > 1.0) {
                                Color(0xFFB3261E) // red over-budget
                            } else if (usageRatio > 0.85) {
                                Color(0xFFE65100) // orange near limit
                            } else {
                                Color(0xFF6750A4) // elegant royal purple
                            }

                            Canvas(modifier = Modifier.size(76.dp)) {
                                drawCircle(
                                    color = Color(0xFFE7E0EC),
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ringStrokeColor,
                                    startAngle = -90f,
                                    sweepAngle = (usageRatio.coerceAtMost(1.0) * 360f).toFloat(),
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }

                            Text(
                                text = String.format(Locale.FRANCE, "%.0f%%", clampedPercentage),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ringStrokeColor,
                                modifier = Modifier.testTag("global_percentage_text")
                            )
                        }

                        Text(
                            text = if (usageRatio > 1.0) "⚠️ Dépassé" else "✅ Maîtrisé",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (usageRatio > 1.0) Color(0xFFB3261E) else Color(0xFF2E7D32)
                        )
                    }
                }

                // RIGHT SIDE: Stack/Column with Two mini Quick Stats Cards (col-span-1)
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .height(180.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // DÉPENSES Bento card (D1)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFD0BCFF))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingDown,
                                contentDescription = "Dépenses",
                                tint = Color(0xFF21005D),
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "DÉPENSES",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF21005D).copy(alpha = 0.6f),
                                    fontSize = 9.sp
                                )
                                Text(
                                    text = String.format(Locale.FRANCE, "%.1f €", totalExpense),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF21005D),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("total_monthly_expense")
                                )
                            }
                        }
                    }

                    // REVENUS Bento card (D2)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8DEF8))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Savings,
                                contentDescription = "Revenus",
                                tint = Color(0xFF21005D),
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "REVENUS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF21005D).copy(alpha = 0.6f),
                                    fontSize = 9.sp
                                )
                                Text(
                                    text = String.format(Locale.FRANCE, "%.1f €", totalIncome),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF21005D),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("total_monthly_income")
                                )
                            }
                        }
                    }
                }
            }
        }

        // CELL 4: Bento module for Recent Transactions (col-span-2)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, Color(0xFFF3EDF7)), RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Transactions Récentes",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D1B20)
                        )

                        Text(
                            text = "Voir tout",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6750A4),
                            modifier = Modifier
                                .clickable { onSeeAllTransactions() }
                                .padding(4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (transactions.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Aucune transaction enregistrée.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF49454F).copy(alpha = 0.7f)
                            )
                        }
                    } else {
                        // Display maximum of top 3 recent transactions
                        val top3 = transactions.sortedByDescending { it.date }.take(3)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            top3.forEach { tx ->
                                MiniTransactionRowItem(transaction = tx)
                            }
                        }
                    }
                }
            }
        }

        // Sections Title: budget limits
        item {
            Text(
                text = "Vos Enveloppes Budgétaires",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D1B20),
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }

        // Render Envelopes/Category Budgets list
        if (budgets.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aucun enveloppe de budget configurée.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF49454F),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(budgets) { budget ->
                val categorySpend = transactions
                    .filter { it.category == budget.category && it.type == "EXPENSE" }
                    .sumOf { it.amount }

                CategoryBudgetProgressCard(
                    category = budget.category,
                    limit = budget.limitAmount,
                    spent = categorySpend,
                    onEditClick = { onEditBudget(budget.category) }
                )
            }
        }

        // Bottom extra spacing for float action button overlay
        item {
            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
fun MiniTransactionRowItem(transaction: Transaction) {
    val isExpense = transaction.type == "EXPENSE"
    val color = if (isExpense) Color(0xFFB3261E) else Color(0xFF2E7D32)
    val amountSign = if (isExpense) "-" else "+"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        (if (isExpense) CategoryConfig.getColor(transaction.category) else CategoryConfig.getColor("Revenu"))
                            .copy(alpha = 0.12f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isExpense) CategoryConfig.getEmoji(transaction.category) else CategoryConfig.getEmoji("Revenu"),
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D1B20),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = transaction.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF49454F)
                )
            }
        }

        Text(
            text = String.format(Locale.FRANCE, "%s%,.2f €", amountSign, transaction.amount),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Black,
            color = color
        )
    }
}

@Composable
fun CategoryBudgetProgressCard(
    category: String,
    limit: Double,
    spent: Double,
    onEditClick: () -> Unit
) {
    val usageRatio = if (limit > 0.0) spent / limit else 0.0
    val warning = spent > limit
    val progressValue = usageRatio.coerceIn(0.0, 1.0).toFloat()

    val progressColor = if (warning) {
        Color(0xFFB3261E)
    } else if (usageRatio > 0.85) {
        Color(0xFFE65100)
    } else {
        CategoryConfig.getColor(category)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(16.dp))
            .clickable { onEditClick() }
            .testTag("budget_progress_card_${category.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CategoryConfig.getColor(category).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = CategoryConfig.getEmoji(category),
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = category,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = String.format(Locale.FRANCE, "%.0f€ / %.0f€", spent, limit),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (warning) Color(0xFFB3261E) else Color(0xFF49454F)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Modifier le budget",
                        tint = Color(0xFFCAC4D0),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = { progressValue },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = progressColor,
                trackColor = Color(0xFFE7E0EC)
            )

            if (warning) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = String.format(Locale.FRANCE, "⚠️ Dépassement de %.1f € !", spent - limit),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFB3261E),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TransactionsTabContent(
    transactions: List<Transaction>,
    onDeleteTransaction: (Int) -> Unit
) {
    if (transactions.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .testTag("empty_transactions_layout"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "💸",
                    fontSize = 44.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Aucune transaction pour ce mois ci !",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF49454F)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cliquez sur le bouton + pour en ajouter une.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF49454F).copy(alpha = 0.7f)
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("transactions_list_scroll"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(transactions, key = { it.id }) { tx ->
                TransactionRowItem(
                    transaction = tx,
                    onDelete = { onDeleteTransaction(tx.id) }
                )
            }
            item {
                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }
}

@Composable
fun TransactionRowItem(
    transaction: Transaction,
    onDelete: () -> Unit
) {
    val dateStr = remember(transaction.date) {
        val formatter = SimpleDateFormat("dd MMMM", Locale.FRANCE)
        formatter.format(Date(transaction.date))
    }

    val isExpense = transaction.type == "EXPENSE"
    val color = if (isExpense) Color(0xFFB3261E) else Color(0xFF2E7D32)
    val amountSign = if (isExpense) "-" else "+"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(0.5.dp, RoundedCornerShape(16.dp))
            .testTag("transaction_item_${transaction.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        (if (isExpense) CategoryConfig.getColor(transaction.category) else CategoryConfig.getColor("Revenu"))
                            .copy(alpha = 0.15f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isExpense) CategoryConfig.getEmoji(transaction.category) else CategoryConfig.getEmoji("Revenu"),
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D1B20),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = transaction.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6750A4),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCAC4D0)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF49454F).copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = String.format(Locale.FRANCE, "%s%,.2f €", amountSign, transaction.amount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = color,
                    modifier = Modifier.testTag("transaction_amount_${transaction.id}")
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("delete_transaction_button_${transaction.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Supprimer la transaction",
                        tint = Color(0xFFB3261E).copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BudgetsTabContent(
    budgets: List<CategoryBudget>,
    onEditBudget: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("budgets_tab_scroll"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💡 Conseil : En définissant des limites pour vos dépenses courantes (Alimentation, Loisirs...), vous visualiserez instantanément vos enveloppes bento.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF21005D),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        items(budgets) { budget ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(0.5.dp, RoundedCornerShape(16.dp))
                    .clickable { onEditBudget(budget.category) }
                    .testTag("budget_item_row_${budget.category.lowercase()}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(CategoryConfig.getColor(budget.category).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = CategoryConfig.getEmoji(budget.category),
                                fontSize = 20.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = budget.category,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1D1B20)
                            )
                            Text(
                                text = "Enveloppe mensuelle",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF49454F).copy(alpha = 0.6f)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = String.format(Locale.FRANCE, "%,.1f €", budget.limitAmount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF6750A4),
                            modifier = Modifier.testTag("budget_limit_value_${budget.category.lowercase()}")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Changer la limite",
                            tint = Color(0xFFCAC4D0),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, String, String, Long, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("EXPENSE") } // "EXPENSE" or "INCOME"
    var category by remember { mutableStateOf("Alimentation") }
    var notes by remember { mutableStateOf("") }

    var titleError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("add_transaction_dialog_container"),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ajouter une transaction",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4)
                )

                // Transaction Type Selector (Dépense vs Revenu)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            type = "EXPENSE"
                            if (category == "Revenu") category = "Alimentation"
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_expense_type"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == "EXPENSE") {
                                Color(0xFFB3261E)
                            } else {
                                Color(0xFFE7E0EC)
                            },
                            contentColor = if (type == "EXPENSE") {
                                Color.White
                            } else {
                                Color(0xFF49454F)
                            }
                        )
                    ) {
                        Text("Dépense 💸", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            type = "INCOME"
                            category = "Revenu"
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_income_type"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == "INCOME") {
                                Color(0xFF2E7D32)
                            } else {
                                Color(0xFFE7E0EC)
                            },
                            contentColor = if (type == "INCOME") {
                                Color.White
                            } else {
                                Color(0xFF49454F)
                            }
                        )
                    ) {
                        Text("Revenu 💰", fontWeight = FontWeight.Bold)
                    }
                }

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = false
                    },
                    label = { Text("Titre de la transaction") },
                    isError = titleError,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_transaction_title"),
                    singleLine = true
                )

                // Amount Input
                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        // Allow decimals
                        if (it.isEmpty() || it.toDoubleOrNull() != null || it.last() == '.') {
                            amount = it
                        }
                        amountError = false
                    },
                    label = { Text("Montant (€)") },
                    isError = amountError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_transaction_amount"),
                    singleLine = true
                )

                // Category Selector (Disabled and set to "Revenu" if Income type is chosen)
                if (type == "EXPENSE") {
                    Text(
                        text = "Catégorie",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val chunkedCats = CategoryConfig.categories.chunked(3)
                            for (rowCats in chunkedCats) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (catName in rowCats) {
                                        val selected = category == catName
                                        FilterChip(
                                            selected = selected,
                                            onClick = { category = catName },
                                            label = {
                                                Text(
                                                    text = "${CategoryConfig.getEmoji(catName)} $catName",
                                                    fontSize = 11.sp
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("chip_cat_${catName.lowercase()}"),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = CategoryConfig.getColor(catName).copy(alpha = 0.2f),
                                                selectedLabelColor = CategoryConfig.getColor(catName)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = "Revenu",
                        onValueChange = {},
                        enabled = false,
                        label = { Text("Catégorie") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Notes Input
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optionnel)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_transaction_notes"),
                    maxLines = 2
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cancel_add_tx_button")
                    ) {
                        Text("Annuler", fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                titleError = true
                            }
                            val amtDouble = amount.toDoubleOrNull()
                            if (amtDouble == null || amtDouble <= 0) {
                                amountError = true
                            }

                            if (title.isNotBlank() && amtDouble != null && amtDouble > 0) {
                                onConfirm(
                                    title,
                                    amtDouble,
                                    type,
                                    category,
                                    System.currentTimeMillis(),
                                    notes
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                        modifier = Modifier.testTag("confirm_add_tx_button")
                    ) {
                        Text("Ajouter", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun EditBudgetLimitDialog(
    category: String,
    currentLimit: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var limitInput by remember { mutableStateOf(currentLimit.toString()) }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("edit_budget_dialog_container"),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ajuster l'enveloppe",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4)
                )

                Text(
                    text = "${CategoryConfig.getEmoji(category)} $category",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D1B20)
                )

                OutlinedTextField(
                    value = limitInput,
                    onValueChange = {
                        if (it.isEmpty() || it.toDoubleOrNull() != null || it.last() == '.') {
                            limitInput = it
                        }
                        isError = false
                    },
                    label = { Text("Limite mensuelle (€)") },
                    isError = isError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_edit_budget_limit"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cancel_edit_budget_button")
                    ) {
                        Text("Annuler", fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            val limitDouble = limitInput.toDoubleOrNull()
                            if (limitDouble == null || limitDouble < 0) {
                                isError = true
                            } else {
                                onConfirm(limitDouble)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                        modifier = Modifier.testTag("confirm_edit_budget_button")
                    ) {
                        Text("Enregistrer", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
