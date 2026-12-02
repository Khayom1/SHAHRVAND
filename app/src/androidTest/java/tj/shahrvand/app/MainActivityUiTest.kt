package tj.shahrvand.app

import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun authModeTabsExposeSelectionAndSwitchRegistrationFields() {
        composeRule.onNodeWithText("Регистрация").assertIsSelected()
        composeRule.onNodeWithText("Ном").assertIsDisplayed()

        composeRule.onNodeWithText("Вход").performClick()

        composeRule.onNodeWithText("Вход").assertIsSelected()
        composeRule.onNodeWithText("Ном").assertDoesNotExist()
        composeRule.onNodeWithText("Логин").assertIsDisplayed()
        composeRule.onNodeWithText("Парол").assertIsDisplayed()
    }
}
