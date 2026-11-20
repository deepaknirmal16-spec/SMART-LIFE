package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class TouchAndNavigationRegressionTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
    fun phoneTouchNavigationAndHomeControlsRespondCleanly() {
        composeTestRule.waitForIdle()

        // 1. Language selector opens sheet, switches language, and dismisses cleanly
        composeTestRule.onNodeWithTag("language_selector_button").performTouchInput { click() }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("language_option_hi").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("language_option_hi").assertIsDisplayed().performTouchInput { click() }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("language_option_hi").fetchSemanticsNodes().isEmpty()
        }

        composeTestRule.onNodeWithTag("language_selector_button").performTouchInput { click() }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("language_option_en").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("language_option_en").assertIsDisplayed().performTouchInput { click() }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("language_option_en").fetchSemanticsNodes().isEmpty()
        }

        // 2. Theme toggle and audience filter respond to touch
        composeTestRule.onNodeWithTag("theme_toggle_button").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_audience_chip_children").performTouchInput { click() }
        composeTestRule.waitForIdle()

        // 3. Account CTA navigates to AuthScreen and back
        composeTestRule.onNodeWithTag("home_open_account_button").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("auth_screen_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_back_button").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_screen_list").assertIsDisplayed()

        // 4. AI Teacher button on Home navigates to AiTeacherScreen
        composeTestRule.onNodeWithTag("home_screen_list").performScrollToNode(hasTestTag("home_ai_teacher_button"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_ai_teacher_button").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_teacher_screen_list").assertIsDisplayed()

        // 5. All bottom NavigationBar tabs switch destinations cleanly
        composeTestRule.onNodeWithTag("nav_my_learning").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("my_learning_screen_list").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_explore").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("explore_screen_list").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_profile").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_screen_list").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_home").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_screen_list").assertIsDisplayed()

        // 6. Continue Learning opens LessonDetailScreen and back returns without OOM
        composeTestRule.onNodeWithTag("home_screen_list").performScrollToNode(hasTestTag("continue_starter_button"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("continue_starter_button").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lesson_detail_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lesson_back_button").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_screen_list").assertIsDisplayed()

        // 7. Daily Challenge option responds and shows feedback
        composeTestRule.onNodeWithTag("home_screen_list").performScrollToNode(hasTestTag("daily_challenge_option_1"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("daily_challenge_option_1").performTouchInput { click() }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Great job! That's correct.")
                .fetchSemanticsNodes().isNotEmpty() ||
                composeTestRule.onAllNodesWithText("Not quite — let's review why.")
                    .fetchSemanticsNodes().isNotEmpty()
        }

        // 8. Academy shelf course card and Subject card navigate properly
        composeTestRule.onNodeWithTag("home_screen_list").performScrollToNode(hasTestTag("home_academy_shelf"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_academy_course_academy_python_programming").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("academy_course_detail_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("academy_back_button").performTouchInput { click() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_screen_list").performScrollToNode(hasTestTag("subject_card_programming"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("subject_card_programming").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("subject_back_button").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w800dp-h1280dp-xxxhdpi")
    fun tabletNavigationRailAndXxxhdpiAssetsRespondWithoutOom() {
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_screen_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_toggle_button").performTouchInput { click() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_explore").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("explore_screen_list").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_ai_teacher").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_teacher_screen_list").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_my_learning").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("my_learning_screen_list").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_profile").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_screen_list").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_home").performTouchInput { click() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_screen_list").assertIsDisplayed()
    }
}
