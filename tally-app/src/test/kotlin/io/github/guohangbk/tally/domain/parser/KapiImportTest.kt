package io.github.guohangbk.tally.domain.parser

import io.github.guohangbk.tally.domain.model.BillType
import io.github.guohangbk.tally.domain.model.ImportSourceType
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 咔皮记账导出的「收支账单」主表：日期和时间分列、金额是正数、类型决定收支方向。
 * 这里用 XlsxCodec 合成同样的工作簿，不依赖真实文件。
 */
class KapiImportTest {
    private val header = listOf(
        "日期", "时间", "类型", "金额", "一级分类", "二级分类", "标签", "账户",
        "计入收支", "计入预算", "所属账本", "备注", "分摊明细",
    )

    private fun table(vararg rows: List<String>): ParsedTable {
        val bytes = XlsxCodec.write(
            listOf(
                XlsxSheet("收支账单", listOf(header) + rows),
                XlsxSheet("内部转账", listOf(listOf("日期", "时间", "类型", "金额", "转入账户", "转出账户", "备注"))),
            ),
        )
        return ImportParsers.readTable(bytes, "kapi.xlsx")
    }

    @Test
    fun `咔皮表头能被自动识别`() {
        val table = table(
            listOf("2026-12-04", "17:22:06", "支出", "35", "住房", "", "住房、固定支出", "微信", "是", "否", "总账本", "房租", ""),
        )
        assertEquals(ImportSourceType.KAPI, table.sourceType)
        assertEquals("kapi.xlsx", table.fileName)
        assertEquals(1, table.headerRow)
        assertEquals(listOf("账户", "计入预算", "分摊明细"), table.ignoredColumns)
    }

    @Test
    fun `日期时间金额分类标签账本备注按列落位`() {
        val row = ImportParsers.parseRows(
            table(
                listOf("2026-12-04", "17:22:06", "支出", "35", "住房", "", "住房、固定支出", "微信", "是", "否", "总账本", "房租", ""),
            ),
        ).single()

        assertTrue(row.isValid)
        assertEquals(ImportParsers.parseDate("2026-12-04 17:22:06"), row.occurredAt)
        assertEquals(BillType.EXPENSE, row.type)
        assertEquals(3500L, row.amountMinor)
        assertEquals("住房", row.categoryL1Name)
        assertNull(row.categoryL2Name)
        assertEquals(listOf("住房", "固定支出"), row.tagNames)
        assertEquals("总账本", row.ledgerName)
        assertEquals("房租", row.note)
        assertFalse(row.excludedFromStats)
        assertFalse(row.isRefund)
    }

    @Test
    fun `计入收支为否时排除统计但计入预算不改变统计口径`() {
        val row = ImportParsers.parseRows(
            table(
                listOf("2026-12-04", "08:00:00", "支出", "12.50", "餐饮", "早餐", "", "支付宝", "否", "是", "", "", ""),
            ),
        ).single()

        assertTrue(row.isValid)
        assertTrue(row.excludedFromStats)
    }

    @Test
    fun `计入预算为否不能误当成不计入收支`() {
        val row = ImportParsers.parseRows(
            table(
                listOf("2026-12-04", "08:00:00", "支出", "12.50", "餐饮", "早餐", "", "支付宝", "是", "否", "", "", ""),
            ),
        ).single()

        assertTrue(row.isValid)
        assertFalse(row.excludedFromStats)
    }

    @Test
    fun `收入与退款按类型落成收入和支出退款`() {
        val rows = ImportParsers.parseRows(
            table(
                listOf("2026-12-04", "09:00:00", "收入", "150", "工资", "", "", "银行卡", "是", "是", "", "兼职", ""),
                listOf("2026-12-04", "10:00:00", "退款", "20", "购物", "", "", "支付宝", "是", "是", "", "退货款", ""),
                listOf("2026-12-04", "11:00:00", "支出", "-8", "餐饮", "午餐", "", "微信", "是", "是", "", "负数退款", ""),
            ),
        )

        assertEquals(BillType.INCOME, rows[0].type)
        assertEquals(15000L, rows[0].amountMinor)
        assertFalse(rows[0].isRefund)

        assertEquals(BillType.EXPENSE, rows[1].type)
        assertEquals(2000L, rows[1].amountMinor)
        assertTrue(rows[1].isRefund)

        assertEquals(BillType.EXPENSE, rows[2].type)
        assertEquals(800L, rows[2].amountMinor)
        assertTrue(rows[2].isRefund)
    }

    @Test
    fun `所属账本为空不算坏行`() {
        val row = ImportParsers.parseRows(
            table(
                listOf("2026-12-04", "12:00:00", "支出", "25", "交通", "", "", "", "是", "是", "", "地铁", ""),
            ),
        ).single()

        assertTrue(row.isValid)
        assertNull(row.ledgerName)
        assertNotNull(row.occurredAt)
    }

    @Test
    fun `缺少分类仍判为坏行`() {
        val row = ImportParsers.parseRows(
            table(
                listOf("2026-12-04", "12:00:00", "支出", "25", "", "", "", "", "是", "是", "", "地铁", ""),
            ),
        ).single()

        assertTrue(row.errors.contains("缺少分类"))
    }
}
