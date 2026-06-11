package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BudgetDatabase
import com.example.data.repository.BudgetRepository
import com.example.ui.screens.BudgetDashboardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.BudgetViewModel
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  private lateinit var database: BudgetDatabase
  private lateinit var repository: BudgetRepository
  private lateinit var viewModel: BudgetViewModel

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    
    // Create an in-memory SQLite database
    database = Room.inMemoryDatabaseBuilder(context, BudgetDatabase::class.java)
      .allowMainThreadQueries()
      .build()

    repository = BudgetRepository(
      transactionDao = database.transactionDao(),
      categoryBudgetDao = database.categoryBudgetDao()
    )

    viewModel = BudgetViewModel(repository)
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun budget_dashboard_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme {
        BudgetDashboardScreen(viewModel = viewModel)
      }
    }

    // Capture visual screenshot verifying M3 components
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
