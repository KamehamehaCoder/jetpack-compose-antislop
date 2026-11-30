package dev.composeantislop.catalog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogTest {
    @get:Rule
    val compose = createAndroidComposeRule<CatalogActivity>()

    @Test
    fun filtersWorkInLightAppearanceAndSurviveRecreation() {
        assertFontScale()
        compose.onNodeWithText("Library settings").assertIsDisplayed()
        openFilters()
        compose.onNodeWithText("Downloaded only").performScrollTo().performClick().assertIsOn()
        compose.onNodeWithText("Apply filters").performScrollTo().performClick()
        compose.onNodeWithText("Downloaded titles").performScrollTo().assertIsDisplayed()

        compose.activityRule.scenario.recreate()

        compose.onNodeWithText("Downloaded titles").performScrollTo().assertIsDisplayed()
        openFilters()
        compose.onNodeWithText("Downloaded only").performScrollTo().assertIsOn()
    }

    @Test
    fun darkAppearanceAndBackDismissalKeepAppliedFilters() {
        assertFontScale()
        compose.onNodeWithText("Dark appearance").performScrollTo().performClick().assertIsOn()
        openFilters()
        compose.onNodeWithText("Cancel").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Downloaded only").performScrollTo().performClick()
        pressBack()

        compose.onNodeWithText("Library filters").assertDoesNotExist()
        compose.onNodeWithText("All titles").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Dark appearance").performScrollTo().assertIsOn()
    }

    private fun openFilters() {
        compose.onNodeWithText("Filters").performScrollTo().performClick()
        compose.onNodeWithText("Library filters").assertIsDisplayed()
    }

    private fun assertFontScale() {
        val requested = InstrumentationRegistry.getArguments().getString("fontScale") ?: return
        assertEquals(requested.toFloat(), compose.activity.resources.configuration.fontScale, 0.01f)
    }
}
