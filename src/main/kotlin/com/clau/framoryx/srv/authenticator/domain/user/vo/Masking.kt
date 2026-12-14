package com.clau.framoryx.srv.authenticator.domain.user.vo

private const val MASK_CHARACTER = '*'

fun String.maskKeepingLast(visibleCount: Int): String {
    if (length <= visibleCount) {
        return MASK_CHARACTER.toString().repeat(length)
    }

    return MASK_CHARACTER.toString().repeat(length - visibleCount) + takeLast(visibleCount)
}

fun String.maskEmail(): String {
    val localPart = substringBefore('@')
    val domain = substringAfter('@', missingDelimiterValue = "")

    return "${localPart.take(1)}${MASK_CHARACTER.toString().repeat(3)}@$domain"
}
