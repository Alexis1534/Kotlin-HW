package ru.student.pledge

import android.os.Looper
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w412dp-h892dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PledgeTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    // сбрасываем взносы и избранное, чтобы тесты не зависели от порядка запуска
    @After fun resetTestData() {
        ui.activity.getSharedPreferences("pledge", android.content.Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    private fun waitForPage() {
        ui.waitForIdle()
        // пропускаем две секунды загрузки, чтобы тест не ждал их в реальном времени
        shadowOf(Looper.getMainLooper()).idleFor(2300, TimeUnit.MILLISECONDS)
        ui.waitUntil(timeoutMillis = 8000) {
            ui.onAllNodesWithText("Загружаем данные…").fetchSemanticsNodes().isEmpty()
        }
        ui.waitForIdle()
    }

    @Test fun fromFavoritesToContributionAndWallet() {
        ui.onNodeWithText("Загружаем данные…").assertExists()
        waitForPage()
        ui.onNodeWithText("Luma").assertIsDisplayed()
        ui.onAllNodesWithContentDescription("Добавить в избранное")[0].performClick()
        ui.onNodeWithText("Избранное").performClick()
        waitForPage()
        ui.onNodeWithText("Luma").performClick()
        waitForPage()
        ui.onNodeWithText("Что влияет на прогноз?").performScrollTo().performClick()
        waitForPage()
        ui.onNodeWithText("Основания прогноза").assertExists()
        ui.onNodeWithText("Что может измениться").assertExists()
        ui.onNodeWithContentDescription("Назад").performClick()
        waitForPage()
        ui.onNodeWithText("Студия Northform").performScrollTo().performClick()
        waitForPage()
        ui.onNodeWithText("Рейтинг 4,8 из 5").assertExists()
        ui.onNodeWithContentDescription("Назад").performClick()
        waitForPage()
        ui.onNodeWithText("Поддержать проект").performClick()
        ui.onNodeWithText("Я понимаю, что краудфандинг не гарантирует результат").performClick()
        ui.onNodeWithText("Проверить операцию").performClick()
        ui.onNodeWithText("Подтвердить взнос").performClick()
        ui.onNodeWithText("Моё участие").performClick()
        waitForPage()
        ui.onNodeWithText("Подтверждённые взносы").assertExists()
        ui.onNodeWithText("Luma").performScrollTo().performClick()
        waitForPage()
        ui.onNodeWithText("Вы поддержали проект").assertIsNotEnabled()
        ui.onNodeWithContentDescription("Назад").performClick()
        waitForPage()
        ui.onNodeWithText("Профиль").performClick()
        waitForPage()
        ui.onNodeWithText("Саша Орлов").assertIsDisplayed()
        ui.onNodeWithText("9,98 TON").assertExists()
        ui.onNodeWithText("Мой кошелёк").performClick()
        waitForPage()
        ui.onNodeWithText("9,98 TON").assertExists()

        val restored = UserModel(ui.activity.application)
        Assert.assertEquals(202, restored.spent)
        Assert.assertEquals(2, restored.contribution(1))
        Assert.assertTrue("1" in restored.favorites)
    }

    @Test fun filtersAndRotation() {
        waitForPage()
        ui.onNodeWithText("Игры").performClick()
        ui.onNodeWithText("Перевал").assertExists()
        ui.onNodeWithText("Luma").assertDoesNotExist()
        ui.onNodeWithText("Все").performClick()
        ui.onNode(hasSetTextAction()).performTextInput("люстра")
        ui.onNodeWithText("Проектов не найдено").assertExists()
        ui.onAllNodesWithText("Сбросить поиск")[0].performClick()
        ui.onNode(hasSetTextAction()).performTextInput("Northform")
        ui.activityRule.scenario.recreate()
        waitForPage()
        ui.onNodeWithText("Northform").assertExists()
        ui.onNodeWithText("Luma").performClick()
        waitForPage()
        ui.onNodeWithText("Поддержать проект").performClick()
        ui.onNodeWithText("5 000 ₽").performClick()
        ui.onNodeWithText("Проверить операцию").assertIsNotEnabled()
        ui.onNodeWithText("Недостаточно средств. Выберите меньшую сумму.").assertExists()
    }

    // при возврате из карточки фильтр по играм должен остаться
    @Test fun openProjectAndReturnToFilteredList() {
        waitForPage()
        ui.onNodeWithText("Игры").performClick()
        ui.onNodeWithText("Перевал").performClick()
        waitForPage()
        ui.onNodeWithText("Сбор 62%").assertExists()
        ui.onNodeWithText("74%").assertExists()
        ui.onNodeWithContentDescription("Добавить в избранное").performClick()
        ui.activityRule.scenario.recreate()
        waitForPage()
        ui.onNodeWithContentDescription("Убрать из избранного").assertIsDisplayed()
        ui.onNodeWithContentDescription("Назад").performClick()
        waitForPage()
        ui.onNodeWithText("Luma").assertDoesNotExist()
        ui.onNodeWithText("Избранное").performClick()
        waitForPage()
        ui.onNodeWithText("Перевал").assertIsDisplayed()
        ui.onNodeWithContentDescription("Убрать из избранного").performClick()
        ui.onNodeWithText("Сохраните проект сердечком в ленте").assertExists()
    }

    @Test @Config(qualifiers = "w800dp-h360dp-land-xhdpi")
    fun landscape() {
        waitForPage()
        ui.onNodeWithText("Luma").performScrollTo().performClick()
        waitForPage()
        ui.onNodeWithText("Поддержать проект").assertIsDisplayed()
        ui.onNodeWithContentDescription("Назад").performClick()
        waitForPage()
        ui.onNodeWithText("Избранное").performClick()
        waitForPage()
        ui.onNodeWithText("Сохраните проект сердечком в ленте").assertExists()
        ui.onNodeWithText("Кошелёк").performClick()
        waitForPage()
        ui.onNodeWithText("К проектам").performScrollTo().performClick()
        waitForPage()
        ui.onNode(hasScrollToIndexAction() and hasScrollAction() and hasAnyDescendant(hasText("Luma"))).performScrollToIndex(0)
        ui.onNodeWithText("Проекты для поддержки").assertExists()
    }
}
