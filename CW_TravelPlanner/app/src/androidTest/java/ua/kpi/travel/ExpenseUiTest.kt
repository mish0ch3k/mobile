package ua.kpi.travel

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/** Сценарій 3: облік витрат (UI-09 … UI-11, UI-16). */
@RunWith(AndroidJUnit4::class)
class ExpenseUiTest : BaseUiTest() {

    private fun openBudgetAndAdd(title: String, amount: String) {
        openTab("Бюджет")
        waitForText("Підсумок")
        rule.onNodeWithTag("addExpense").performClick()
        waitFor(hasTestTag("expenseTitle"))
        rule.onNodeWithTag("expenseTitle").performTextInput(title)
        rule.onNodeWithTag("expenseAmount").performTextInput(amount)
        rule.onNodeWithTag("expenseSave").performClick()
    }

    /** UI-09. Витрата 500 UAH при бюджеті 2000 UAH: з'являється у списку, залишок стає 1 500 UAH. */
    @Test
    fun addExpense_updatesBudgetSummary() {
        val trip = unique("Бюджет-тест")
        createTrip(trip, budget = "2000")
        openBudgetAndAdd("Квитки на потяг", "500")
        scrollToText("Квитки на потяг")
        scrollToText("Залишок")
        assertShown("1 500 UAH")                               // «Залишок»
        assertShown("У межах бюджету", substring = true)
        deleteOpenedTrip(trip)
    }

    /** UI-10. Нульова сума відхиляється валідацією, діалог не закривається. */
    @Test
    fun zeroAmount_showsValidationError() {
        val trip = unique("Нуль-тест")
        createTrip(trip, budget = "1000")
        openBudgetAndAdd("Кава", "0")
        assertShown("Сума має бути більшою за нуль")
        assertShown("Нова витрата")
        button("Скасувати").performClick()
        scrollToText("Витрат ще немає")
        deleteOpenedTrip(trip)
    }

    /** UI-11. Видалена витрата зникає зі списку, сума повертається до нуля. */
    @Test
    fun deleteExpense_removesItFromList() {
        val trip = unique("Видалення-витрати")
        createTrip(trip, budget = "1000")
        openBudgetAndAdd("Таксі", "250")
        scrollToText("Таксі")
        rule.onNodeWithContentDescription("Видалити витрату").performClick()
        waitForGone("Таксі")
        scrollToText("Витрат ще немає")
        scrollToText("Залишок")
        assertShown("1 000 UAH")                               // залишок знову дорівнює бюджету
        deleteOpenedTrip(trip)
    }

    /** UI-16 (дефект D-04). Сума «NaN» відхиляється так само, як нуль, і бюджет не стає «NaN UAH». */
    @Test
    fun nanAmount_isRejected() {
        val trip = unique("Сума-тест")   // без «NaN» у назві, бо нижче шукаємо цей текст на екрані
        createTrip(trip, budget = "1000")
        openBudgetAndAdd("Сувеніри", "NaN")
        assertShown("Сума має бути більшою за нуль")
        button("Скасувати").performClick()
        scrollToText("Витрат ще немає")
        rule.onAllNodesWithText("NaN", substring = true).assertCountEquals(0)
        deleteOpenedTrip(trip)
    }
}
