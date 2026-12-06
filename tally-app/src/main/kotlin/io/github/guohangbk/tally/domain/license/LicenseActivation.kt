package io.github.guohangbk.tally.domain.license

/** 激活结果只有两种：成功写入许可证，或激活码无效。 */
sealed interface LicenseActivation {
    data class Success(val licenseId: String, val name: String?) : LicenseActivation
    data object Invalid : LicenseActivation
}
