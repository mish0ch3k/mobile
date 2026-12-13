package ua.kpi.travel

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/** Сценарій 4: список речей (UI-12 … UI-15). */
@RunWith(AndroidJUnit4::class)
class PackingUiTest : BaseUiTest() {

    private fun openPacking() {
        openTab("Речі")
        waitFor(hasTestTag("packingName"))
    }

    private fun addItem(name: String) {
        rule.onNodeWithTag("packingName").performTextInput(name)
        rule.onNodeWithTag("packingAdd").performClick()
        scrollToText(name)
    }

    /** Текст кнопки починається з пробілів після іконки, тому шукаємо за підрядком. */
    private fun recommendButton() = rule.onNode(hasText("Рекомендувати речі", substring = true) and hasClickAction())

    private fun checkbox(name: String) = rule.onNode(isToggleable() and hasAnySibling(hasText(name)))

    /** UI-12. Власна річ додається до списку, поле вводу очищується, прогрес «0 з 1». */
    @Test
    fun addOwnItem_appearsInList() {
        val trip = unique("Речі-тест")
        createTrip(trip)
        openPacking()
        assertShown("0 з 0")
        addItem("Павербанк")
        assertShown("0 з 1")
        rule.onNodeWithTag("packingName").assert(hasText("Павербанк").not()) // поле очищено
        deleteOpenedTrip(trip)
    }

    /** UI-13. Позначка «зібрано» закреслює річ і змінює прогрес на «1 з 1». */
    @Test
    fun togglePacked_updatesProgress() {
        val trip = unique("Зібрано-тест")
        createTrip(trip)
        openPacking()
        addItem("Паспорт")
        checkbox("Паспорт").assertIsOff().performClick()
        assertShown("1 з 1")
        checkbox("Паспорт").assertIsOn()
        deleteOpenedTrip(trip)
    }

    /** UI-14. «Рекомендувати речі» додає список за шаблоном, повторне натискання не дублює речі. */
    @Test
    fun recommend_addsItemsWithoutDuplicates() {
        val trip = unique("Рекомендації-тест")
        createTrip(trip)
        openPacking()
        recommendButton().performClick()
        assertShown("Додано речей:", substring = true)
        waitForGone("Додано речей:", substring = true, timeoutMs = 15_000)
        recommendButton().performClick()
        assertShown("Усі рекомендовані речі вже у списку")
        deleteOpenedTrip(trip)
    }

    /** UI-15. Видалена річ зникає зі списку. */
    @Test
    fun deleteItem_removesIt() {
        val trip = unique("Видалення-речі")
        createTrip(trip)
        openPacking()
        addItem("Парасолька")
        rule.onNode(hasContentDescription("Видалити") and hasAnySibling(hasText("Парасолька"))).performClick()
        waitForGone("Парасолька")
        assertShown("0 з 0")
        deleteOpenedTrip(trip)
    }
}
