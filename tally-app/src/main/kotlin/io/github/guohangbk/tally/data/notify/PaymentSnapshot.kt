package io.github.guohangbk.tally.data.notify

/** 一条通知的原始快照：只看这几个字段，不碰系统通知对象的其他内容。 */
data class PaymentSnapshot(
    val packageName: String,
    val title: String,
    val text: String,
    val extras: Map<String, String>,
    val atMillis: Long,
    /** 应用的中文名（「抖音省省」这种）：AI 认分类时它比包名有用，取不到就留空。 */
    val appName: String = "",
)
