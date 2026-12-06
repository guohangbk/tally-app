package io.github.guohangbk.tally.ui.common

import androidx.compose.runtime.Composable
import io.github.guohangbk.tally.ui.design.TallyConfirmDialog

/**
 * 免费额度拦截：当前页面先告知上限，再由用户决定去不去 Pro。
 * 不直接跳页，避免点一次「＋」就被带走。
 */
@Composable
fun FreeQuotaDialog(
    feature: String,
    limit: Int,
    unit: String = "个",
    onDismiss: () -> Unit,
    onOpenPro: () -> Unit,
) {
    TallyConfirmDialog(
        title = "额度已满",
        message = "免费版最多 $limit $unit$feature，如有需求可升级至 Pro 版本。",
        confirmLabel = "查看 Pro 权益",
        dismissLabel = "先不升级",
        onConfirm = onOpenPro,
        onDismiss = onDismiss,
    )
}
