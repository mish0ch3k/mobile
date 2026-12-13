package ua.kpi.travel

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.rule.GrantPermissionRule
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.rules.TestRule

/**
 * Спільна основа UI-тестів (Миронов Г. Р., роль — тестувальник).
 *
 * Тести запускають справжню MainActivity з реальною БД Room, тому кожна подорож отримує
 * унікальну назву (суфікс із часу), а після перевірок видаляється через інтерфейс.
 * Запис у Room і Flow працюють на Dispatchers.IO, якого Compose Test не відстежує,
 * тому стан екрана перевіряється через [waitForText] / [waitForGone] з тайм-аутом.
 */
abstract class BaseUiTest {

    /** На Android 13+ дозвіл на сповіщення видається заздалегідь, щоб системний діалог не перекривав UI. */
    @get:Rule(order = 0)
    val notifications: TestRule =
        if (Build.VERSION.SDK_INT >= 33) GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)
        else RuleChain.emptyRuleChain()

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    protected fun unique(prefix: String) = "$prefix ${System.currentTimeMillis() % 100_000}"

    protected fun waitForText(text: String, substring: Boolean = false, timeoutMs: Long = TIMEOUT) =
        rule.waitUntil(timeoutMs) { rule.onAllNodesWithText(text, substring).fetchSemanticsNodes().isNotEmpty() }

    protected fun waitForGone(text: String, substring: Boolean = false, timeoutMs: Long = TIMEOUT) =
        rule.waitUntil(timeoutMs) { rule.onAllNodesWithText(text, substring).fetchSemanticsNodes().isEmpty() }

    protected fun waitFor(matcher: SemanticsMatcher, timeoutMs: Long = TIMEOUT) =
        rule.waitUntil(timeoutMs) { rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    /** Кнопка з текстом (на відміну від заголовка чи підпису з тим самим словом). */
    protected fun button(text: String) = rule.onNode(hasText(text) and hasClickAction())

    /**
     * Створює подорож через форму «Нова подорож» (дати за замовчуванням: +7…+9 днів від сьогодні)
     * і чекає переходу на екран деталей.
     */
    protected fun createTrip(title: String, destination: String = "Київ", budget: String = "") {
        waitForText("Мої подорожі")
        rule.onNodeWithTag("addTrip").performClick()
        waitFor(hasTestTag("title"))
        rule.onNodeWithTag("title").performTextInput(title)
        rule.onNodeWithTag("destination").performTextInput(destination)
        if (budget.isNotEmpty()) rule.onNodeWithTag("budget").performScrollTo().performTextInput(budget)
        rule.onNodeWithTag("save").performScrollTo().performClick()
        // Після збереження застосунок відкриває деталі подорожі з вкладками
        waitFor(hasText("Маршрут") and hasClickAction())
        waitForText(title)
    }

    /** Видаляє відкриту подорож через іконку в TopAppBar і діалог підтвердження. */
    protected fun deleteOpenedTrip(title: String) {
        openTab("Маршрут") // на вкладці «Речі» є інші іконки з описом «Видалити»
        rule.onNodeWithContentDescription("Видалити").performClick()
        waitForText("Видалити подорож?")
        button("Видалити").performClick()
        waitForText("Мої подорожі")
        waitForGone(title)
    }

    protected fun openTab(name: String) {
        button(name).performClick()
        rule.waitForIdle()
    }

    protected fun assertShown(text: String, substring: Boolean = false) {
        waitForText(text, substring)
        rule.onAllNodesWithText(text, substring)[0].assertExists()
    }

    /**
     * Прокручує вертикальний список вкладки (LazyColumn — перший вузол зі ScrollToIndex) до елемента з текстом.
     * LazyColumn компонує лише видимі рядки, тому без прокрутки нижні елементи «не існують» для тесту.
     */
    protected fun scrollToText(text: String, substring: Boolean = false) {
        rule.waitUntil(TIMEOUT) {
            runCatching {
                rule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText(text, substring))
            }.isSuccess
        }
        assertShown(text, substring)
    }

    protected fun clickText(text: String) = rule.onNodeWithText(text).performClick()

    companion object { const val TIMEOUT = 10_000L }
}
