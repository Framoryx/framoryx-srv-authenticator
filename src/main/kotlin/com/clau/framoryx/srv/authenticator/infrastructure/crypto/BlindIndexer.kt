package com.clau.framoryx.srv.authenticator.infrastructure.crypto

fun interface BlindIndexer {
    fun compute(value: String, context: String): String
}
