package io.github.guohangbk.tally.data.ingest

import io.github.guohangbk.tally.data.ai.AiBillDraftService
import io.github.guohangbk.tally.data.ai.BillDraftOutcome
import io.github.guohangbk.tally.domain.ai.AiTurn
import io.github.guohangbk.tally.domain.ingest.ExtractedBill
import io.github.guohangbk.tally.domain.ingest.IngestKeys
import io.github.guohangbk.tally.domain.ingest.IngestRequest
import io.github.guohangbk.tally.domain.ingest.LlmExtractor
import io.github.guohangbk.tally.domain.ingest.originMap
import io.github.guohangbk.tally.domain.model.DraftField
import io.github.guohangbk.tally.domain.parser.QuickNoteCatalog

/**
 * 对话通道的小莉适配器：免费版也保留。
 *
 * 管线补缺（`extract`）只有 Pro 子类才实现；免费版这里返回空，且运行时 `allowLlm` 本来就是 false。
 */
open class DefaultLlmExtractor(
    protected val service: AiBillDraftService,
    protected val catalog: suspend () -> QuickNoteCatalog,
) : LlmExtractor {
    override suspend fun extract(
        request: IngestRequest,
        outboundText: String,
        rawText: String,
        missing: List<String>,
    ): List<ExtractedBill> = emptyList()

    override suspend fun extractChat(
        request: IngestRequest,
        message: String,
        rawText: String,
        history: List<AiTurn>,
    ): List<ExtractedBill> {
        val outcome = service.extract(
            message = if (request.images.isEmpty() || request.redactedOcrText.isBlank()) {
                message
            } else {
                "$message\n${request.redactedOcrText}"
            },
            images = request.images,
            catalog = catalog(),
            history = history,
            fallbackMillis = request.fallbackMillis,
            localRawText = rawText,
        )
        if (outcome !is BillDraftOutcome.Draft) return emptyList()
        return rowsOfDraft(outcome)
    }
}

internal fun rowsOfDraft(outcome: BillDraftOutcome.Draft): List<ExtractedBill> =
    outcome.bills.map { extracted ->
        val fields = extracted.fields
        ExtractedBill(
            amountMinor = fields.amountMinor,
            type = fields.type,
            occurredAt = fields.occurredAt,
            timePrecision = fields.timePrecision,
            categoryL1Id = fields.categoryL1Id,
            categoryL2Id = fields.categoryL2Id,
            note = fields.note,
            merchant = fields.merchant,
            orderNo = fields.orderNo,
            materialIndex = fields.materialIndex,
            itemIndex = fields.itemIndex,
            origins = originMap(
                IngestKeys.AMOUNT to fields.amountMinor,
                IngestKeys.TYPE to fields.type,
                IngestKeys.DATE to fields.occurredAt.takeIf {
                    DraftField.DATE.name !in extracted.needsConfirmation.map { confirmation -> confirmation.name }
                },
                IngestKeys.CATEGORY to fields.categoryL1Id,
                IngestKeys.NOTE to fields.note,
                IngestKeys.MERCHANT to fields.merchant,
                IngestKeys.ORDER to fields.orderNo,
            ),
            needsConfirmation = extracted.needsConfirmation.map { it.name }.toSet(),
        )
    }
