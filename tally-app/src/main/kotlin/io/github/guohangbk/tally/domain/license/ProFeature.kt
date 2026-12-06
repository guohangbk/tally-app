package io.github.guohangbk.tally.domain.license

/** 0.3.0 开始需要权益判断的能力。核心记账能力不在这里。 */
enum class ProFeature {
    UNLIMITED_LEDGERS,
    ALL_SKINS,
    UNLIMITED_RECURRING,
    UNLIMITED_INSTALLMENTS,
    AUTO_BOOKING,
}

/** 免费版额度。只限制新建，既有的超额数据继续可用。 */
object FreeQuota {
    const val LEDGERS = 3
    const val SKINS = 3
    const val RECURRING = 3
    const val INSTALLMENTS = 3

    fun of(feature: ProFeature): Int = when (feature) {
        ProFeature.UNLIMITED_LEDGERS -> LEDGERS
        ProFeature.ALL_SKINS -> SKINS
        ProFeature.UNLIMITED_RECURRING -> RECURRING
        ProFeature.UNLIMITED_INSTALLMENTS -> INSTALLMENTS
        ProFeature.AUTO_BOOKING -> 0
    }
}

enum class EntitlementTier {
    FREE,
    PRO,
}

data class EntitlementState(
    val pro: Boolean = false,
    val licenseId: String? = null,
    val licensedName: String? = null,
) {
    val tier: EntitlementTier
        get() = if (pro) EntitlementTier.PRO else EntitlementTier.FREE

    fun canUse(feature: ProFeature): Boolean = pro

    /** 免费版额度：只挡“新增”，不挡已有数据与编辑。 */
    fun withinFreeQuota(feature: ProFeature, currentCount: Int): Boolean =
        canUse(feature) || currentCount < FreeQuota.of(feature)
}

