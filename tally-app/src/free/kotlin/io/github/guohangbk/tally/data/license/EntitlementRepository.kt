package io.github.guohangbk.tally.data.license

import io.github.guohangbk.tally.data.db.dao.AppSettingDao
import io.github.guohangbk.tally.domain.license.EntitlementState
import io.github.guohangbk.tally.domain.license.LicenseActivation
import io.github.guohangbk.tally.domain.license.ProFeature
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * 免费版没有许可证体系：权益恒为 FREE，激活永远无效。
 *
 * 公仓只编译这个实现；真实的验签与发码只在私仓 `src/pro`。
 */
class EntitlementRepository(
    @Suppress("UNUSED_PARAMETER") dao: AppSettingDao,
    @Suppress("UNUSED_PARAMETER") private val now: () -> Long = System::currentTimeMillis,
) {
    val state: Flow<EntitlementState> = flowOf(EntitlementState())

    suspend fun current(): EntitlementState = EntitlementState()

    suspend fun canUse(feature: ProFeature): Boolean = false

    suspend fun activate(code: String): LicenseActivation = LicenseActivation.Invalid
}
