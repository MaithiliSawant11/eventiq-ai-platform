package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.planner.BudgetForest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("MICESCAPE", appName)
  }
  @Test
  fun bundledBudgetModelCanBeReadFromAppAssets() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val estimate = BudgetForest(context.assets.open("budget.forest")).estimate("Wedding", 200)
    assertTrue(estimate.isFinite() && estimate > 0)
  }
}
