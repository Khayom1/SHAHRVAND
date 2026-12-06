package tj.shahrvand.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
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
    @Test
    fun guestPlannerRetainsAnEntryWhenReopened() {
        val task = "Санҷиши маҳаллӣ"
        composeRule.onNodeWithText("Бе ҳисоб истифода баред").performScrollTo().performClick()
        composeRule.onNodeWithText("Рӯзгори ман · абзорҳои офлайн").performClick()
        composeRule.onNodeWithText("Нақшаи рӯз ва ҳафта").performScrollTo().performClick()
        val taskField = composeRule.onNodeWithText("Кор").performScrollTo()
        taskField.performTextInput(task)
        composeRule.onNodeWithText(task).assertIsDisplayed()
        taskField.performImeAction()
        composeRule.onNodeWithText("Илова кардан").performScrollTo().performClick()
        val list = composeRule.onNodeWithTag("local-list")
        val savedTask = hasContentDescription(task) or hasText(task)
        list.performScrollToNode(savedTask)
        composeRule.onNodeWithText(task).assertIsDisplayed()

        composeRule.activityRule.scenario.recreate()
        list.performScrollToNode(savedTask)
        composeRule.onNodeWithText(task).assertIsDisplayed()
        composeRule.onNodeWithText("‹ Бозгашт").performClick()
        composeRule.onNodeWithText("Нақшаи рӯз ва ҳафта").performScrollTo().performClick()
        list.performScrollToNode(savedTask)
        composeRule.onNodeWithText(task).assertIsDisplayed()
        composeRule.onNodeWithTag("local-list").performScrollToNode(hasText("Нест кардан"))
        composeRule.onNodeWithText("Нест кардан").performClick()
        composeRule.onNodeWithText(task).assertDoesNotExist()
    }

    @Test
    fun guestHealthJournalSavesWaterWithoutNetwork() {
        composeRule.onNodeWithText("Бе ҳисоб истифода баред").performScrollTo().performClick()
        composeRule.onNodeWithText("Саломатӣ").performClick()
        composeRule.onNodeWithTag("health-journal").performScrollToNode(hasText("+ Об"))
        composeRule.onNodeWithText("+ Об").performClick()
        composeRule.onNodeWithText("250 mL").performClick()
        composeRule.onNodeWithText("Сабт").performClick()
        composeRule.activityRule.scenario.recreate()

        val list = composeRule.onNodeWithTag("health-journal")
        list.performScrollToNode(hasText("Об · 250 mL"))
        composeRule.onNodeWithText("Об · 250 mL").assertIsDisplayed()
        list.performScrollToNode(hasText("Нест кардан"))
        composeRule.onNodeWithText("Нест кардан").performClick()
        list.performScrollToNode(hasText("Об · 0 mL"))
        composeRule.onNodeWithText("Об · 0 mL").assertIsDisplayed()
    }

    @Test
    fun packagedFoodCatalogueSupportsTajikSearchAndGramLogging() {
        composeRule.onNodeWithText("Бе ҳисоб истифода баред").performScrollTo().performClick()
        composeRule.onNodeWithText("Саломатӣ").performClick()
        composeRule.onNodeWithTag("health-journal").performScrollToNode(hasText("+ Ғизо"))
        composeRule.onNodeWithText("+ Ғизо").performClick()
        composeRule.onNodeWithText("Ҷустуҷӯи ғизо").performTextInput("Себи тару")
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodes(hasText("Себи тару тоза бо пӯст")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Себи тару тоза бо пӯст").performClick()
        composeRule.onNodeWithText("Грамм").performTextInput("150")
        composeRule.onNodeWithText("Сабт").performClick()
        val journal = composeRule.onNodeWithTag("health-journal")
        journal.performScrollToNode(hasText("Себи тару тоза бо пӯст"))
        composeRule.onNodeWithText("150 g").assertIsDisplayed()
        journal.performScrollToNode(hasText("Нест кардан"))
        composeRule.onNodeWithText("Нест кардан").performClick()
    }
}
