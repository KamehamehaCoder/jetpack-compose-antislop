package dev.composeantislop.catalog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LibraryFiltersPatternTest {
    @get:Rule
    val compose = createAndroidComposeRule<CatalogActivity>()

    @Test
    fun keepsDraftOnRecreationAndDiscardsItOnDismissal() {
        openPattern()
        tap("Filter books")
        tap("Reset")
        displayed("Show 11 books")
        compose.activityRule.scenario.recreate()
        displayed("Show 11 books")
        pressBack()
        displayed("6 books")
        tap("Filter books")
        displayed("Show 6 books")
    }

    @Test
    fun appliesEmptyResultsAndClearsFiltersFromTheLibrary() {
        openPattern()
        tap("Filter books")
        tap("Reset")
        tap("Poetry")
        displayed("Show 1 book")
        compose.onNodeWithText("Downloaded only").performScrollTo().performClick().assertIsOn()
        tap("Show 0 books")
        displayed("No books match")
        tap("Clear filters")
        displayed("11 books")
    }

    private fun openPattern() = tap("Library filter pattern")

    private fun tap(label: String) {
        val node = compose.onNodeWithText(label)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
    }

    private fun displayed(label: String) {
        val node = compose.onNodeWithText(label)
        if (!node.isDisplayed()) node.performScrollTo()
        node.assertIsDisplayed()
    }
}
