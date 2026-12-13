package ua.kpi.travel

import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/** Сценарій 2: додавання активності в маршрут (UI-05 … UI-08). */
@RunWith(AndroidJUnit4::class)
class ActivityUiTest : BaseUiTest() {

    private fun addActivity(title: String, time: String = "10:00", duration: String = "60") {
        rule.onNodeWithTag("addActivity").performClick()
        waitFor(hasTestTag("activityTitle"))
        rule.onNodeWithTag("activityTitle").performTextReplacement(title)
        rule.onNodeWithTag("activityTime").performTextReplacement(time)
        rule.onNodeWithTag("activityDuration").performTextReplacement(duration)
        rule.onNodeWithTag("activitySave").performClick()
    }

    /** Чекбокс «виконано» у картці конкретної активності. */
    private fun doneCheckbox(title: String) = rule.onNode(isToggleable() and hasParent(hasText(title, substring = true)))

    /** UI-05. Активність з'являється в маршруті, лічильник показує «1, виконано 0». */
    @Test
    fun addActivity_shownInItinerary() {
        val trip = unique("Маршрут-тест")
        createTrip(trip)
        assertShown("0, виконано 0")
        addActivity("Екскурсія містом", "10:00", "90")
        assertShown("Екскурсія містом")
        assertShown("1, виконано 0")
        assertShown("11:30")                                   // час завершення = 10:00 + 90 хв
        deleteOpenedTrip(trip)
    }

    /** UI-06. Некоректний час «25:00» не зберігається: діалог лишається відкритим з помилкою. */
    @Test
    fun invalidTime_showsErrorAndKeepsDialog() {
        val trip = unique("Час-тест")
        createTrip(trip)
        addActivity("Нічна прогулянка", time = "25:00")
        assertShown("Час у форматі ГГ:ХХ")
        assertShown("Нова активність")
        button("Скасувати").performClick()
        waitForGone("Нова активність")
        assertShown("0, виконано 0")                           // нічого не додалося
        deleteOpenedTrip(trip)
    }

    /** UI-07. Позначка «виконано» змінює стан чекбокса і лічильник. */
    @Test
    fun toggleDone_updatesProgress() {
        val trip = unique("Виконано-тест")
        createTrip(trip)
        addActivity("Музей")
        waitForText("Музей")
        doneCheckbox("Музей").assertIsOff().performClick()
        assertShown("1, виконано 1")
        doneCheckbox("Музей").assertIsOn()
        deleteOpenedTrip(trip)
    }

    /** UI-08. Дві активності, що перетинаються в часі, дають попередження про накладку. */
    @Test
    fun overlappingActivities_showConflictWarning() {
        val trip = unique("Накладка-тест")
        createTrip(trip)
        addActivity("Обід", "13:00", "60")
        waitForText("Обід")
        addActivity("Зустріч", "13:30", "60")
        assertShown("Накладки в розкладі: 1")
        assertShown("«Обід» і «Зустріч» (30 хв)", substring = true)
        deleteOpenedTrip(trip)
    }
}
