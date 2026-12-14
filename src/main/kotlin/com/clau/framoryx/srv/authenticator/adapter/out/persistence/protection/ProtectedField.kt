package com.clau.framoryx.srv.authenticator.adapter.out.persistence.protection

enum class ProtectedField(val column: String) {
    EMAIL("email"),
    DOCUMENT("document"),
    PHONE("phone"),
}
