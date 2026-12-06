package io.github.guohangbk.tally.domain.model

import io.github.guohangbk.tally.support.EntityFixtures
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/**
 * 周期任务的免费额度口径：进行中与暂停都占位，完成后释放。
 * 暂停仍占位是为了避免“暂停再新建”绕过上限。
 */
class RecurringRuleViewTest {

    private fun view(status: String) = RecurringRuleView(
        rule = EntityFixtures.recurringRule().copy(status = status),
        ledgerName = "日常账本",
        categoryPath = "住房",
        pendingCount = 0,
        endDescription = "",
    )

    @Test
    fun `进行中占名额`() {
        assertEquals(true, view("ACTIVE").occupiesQuota)
    }

    @Test
    fun `暂停仍占名额`() {
        assertEquals(true, view("PAUSED").occupiesQuota)
    }

    @Test
    fun `完成后释放名额`() {
        assertEquals(false, view("FINISHED").occupiesQuota)
    }
}
