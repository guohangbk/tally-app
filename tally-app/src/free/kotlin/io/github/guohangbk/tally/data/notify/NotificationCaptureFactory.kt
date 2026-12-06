package io.github.guohangbk.tally.data.notify

import io.github.guohangbk.tally.data.ingest.IdempotencyLedger
import io.github.guohangbk.tally.data.ingest.IngestDraftService
import io.github.guohangbk.tally.data.ingest.PendingIngestStore
import io.github.guohangbk.tally.data.license.EntitlementRepository
import io.github.guohangbk.tally.data.preferences.TallyPreferences
import io.github.guohangbk.tally.data.repository.BillRepository
import io.github.guohangbk.tally.domain.ingest.BillIngestor

/** 免费版没有通知抓取：所有通知直接丢弃，不解析、不落盘。 */
private object NoopNotificationCapture : NotificationCapture {
    override suspend fun capture(snapshot: PaymentSnapshot): Boolean = false
}

@Suppress("UNUSED_PARAMETER")
fun createNotificationCapture(
    ingestor: BillIngestor,
    drafts: IngestDraftService,
    pending: PendingIngestStore,
    ledger: IdempotencyLedger,
    bills: BillRepository,
    preferences: TallyPreferences,
    entitlements: EntitlementRepository,
    onPendingAdded: (Int) -> Unit,
): NotificationCapture = NoopNotificationCapture
