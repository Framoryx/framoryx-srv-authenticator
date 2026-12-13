package com.clau.framoryx.srv.authenticator.domain.user.vo.document

private val CPF_PATTERN = Regex("[0-9]{11}")
private val CNPJ_PATTERN = Regex("[A-Z0-9]{12}[0-9]{2}")

internal fun String.isValidDocument(): Boolean {
    return when (length) {
        11 -> isValidCpf()
        14 -> isValidCnpj()
        else -> false
    }
}

private fun String.isValidCpf(): Boolean {
    if (!CPF_PATTERN.matches(this)) {
        return false
    }

    if (all { it == first() }) {
        return false
    }

    val base = take(9)
    val firstDigit = calculateCpfDigit(base)
    val secondDigit = calculateCpfDigit(base + firstDigit)

    return this == "$base$firstDigit$secondDigit"
}

private fun calculateCpfDigit(value: String): Int {
    val initialWeight = value.length + 1

    val sum = value.mapIndexed { index, character ->
        character.digitToInt() * (initialWeight - index)
    }.sum()

    val remainder = sum % 11

    return if (remainder < 2) {
        0
    } else {
        11 - remainder
    }
}

private fun String.isValidCnpj(): Boolean {
    if (!CNPJ_PATTERN.matches(this)) {
        return false
    }

    if (all { it == first() }) {
        return false
    }

    val base = take(12)
    val firstDigit = calculateCnpjDigit(base)
    val secondDigit = calculateCnpjDigit(base + firstDigit)

    return this == "$base$firstDigit$secondDigit"
}

private fun calculateCnpjDigit(value: String): Int {
    val sum = value.reversed().mapIndexed { index, character ->
        val characterValue = character.code - '0'.code
        val weight = index % 8 + 2

        characterValue * weight
    }.sum()

    val remainder = sum % 11

    return if (remainder < 2) {
        0
    } else {
        11 - remainder
    }
}