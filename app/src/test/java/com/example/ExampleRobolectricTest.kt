package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.remote.SafeFirestoreProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun readAppNameFromContext() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Dona Court", appName)
    }

    @Test
    fun safeFirestoreProvider_neverThrowsOnStartup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val result = SafeFirestoreProvider.initialize(context)
        assertNotNull(result.databaseId)
        assertTrue(result.firestore != null || !result.errorMessage.isNullOrBlank())
    }

    @Test
    fun mainActivity_launchesAndRendersHomeScreen() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("connectivity_status_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_book").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_bookings").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_rates").assertIsDisplayed()
    }
}
