package io.github.guohangbk.tally.data.notify

/**
 * 通知抓取的运行时接口。
 *
 * 免费版是 no-op；Pro 版由 `NotificationIngestCoordinator` 实现。
 * 主代码只依赖这个接口，公开仓因此不需要带解析器与抓取协调器。
 */
interface NotificationCapture {
    suspend fun capture(snapshot: PaymentSnapshot): Boolean
}
