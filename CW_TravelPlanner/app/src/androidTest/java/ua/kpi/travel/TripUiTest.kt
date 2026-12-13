package ua.kpi.travel

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/** Сценарій 1: створення подорожі (UI-01 … UI-04). */
@RunWith(AndroidJUnit4::class)
class TripUiTest : BaseUiTest() {

    /** UI-01. Нова подорож зберігається, відкриваються її деталі, а після «Назад» вона є в списку. */
    @Test
    fun createTrip_opensDetailsAndAppearsInList() {
        val title = unique("Тест-подорож")
        createTrip(title, destination = "Одеса")
        assertShown("Одеса ·", substring = true)          // підзаголовок: місто · дати · статус
        rule.onNodeWithContentDescription("Назад").performClick()
        waitForText("Мої подорожі")
        assertShown(title)
        rule.onNodeWithText(title).performClick()
        waitForText("Одеса ·", substring = true)
        deleteOpenedTrip(title)
    }

    /** UI-02. Порожня форма не зберігається: під полями показуються повідомлення валідації. */
    @Test
    fun emptyForm_showsValidationErrors() {
        waitForText("Мої подорожі")
        rule.onNodeWithTag("addTrip").performClick()
        waitFor(hasTestTag("title"))
        rule.onNodeWithTag("save").performScrollTo().performClick()
        assertShown("Вкажіть назву подорожі")
        assertShown("Вкажіть пункт призначення")
        rule.onNodeWithTag("title").assertExists()         // залишилися на формі
        rule.onNodeWithContentDescription("Назад").performClick()
        waitForText("Мої подорожі")
    }

    /** UI-03. Пошук у списку: знаходить подорож за назвою і показує «Нічого не знайдено» для відсутньої. */
    @Test
    fun search_filtersTripList() {
        val title = unique("Пошук-тест")
        createTrip(title)
        rule.onNodeWithContentDescription("Назад").performClick()
        waitForText("Мої подорожі")
        val search = rule.onNode(hasSetTextAction() and hasText("Пошук за назвою або містом"))
        search.performTextInput(title)
        assertShown(title)
        waitForGone("Вихідні у Львові")                    // демо-подорож відфільтрована
        rule.onNode(hasSetTextAction()).performTextInput("ЩоЗавгодноНеіснуюче")
        assertShown("Нічого не знайдено")
        // прибираємо тестові дані
        rule.onNode(hasSetTextAction()).performTextClearance()
        waitForText(title)
        rule.onNodeWithText(title).performClick()
        waitForText(title)
        deleteOpenedTrip(title)
    }

    /** UI-04. Видалення: «Скасувати» зберігає подорож, «Видалити» прибирає її зі списку. */
    @Test
    fun deleteTrip_cancelKeepsAndConfirmRemoves() {
        val title = unique("Видалення-тест")
        createTrip(title)
        rule.onNodeWithContentDescription("Видалити").performClick()
        waitForText("Видалити подорож?")
        button("Скасувати").performClick()
        waitForGone("Видалити подорож?")
        assertShown(title)
        deleteOpenedTrip(title)
        rule.onNodeWithText(title).assertDoesNotExist()
    }
}
