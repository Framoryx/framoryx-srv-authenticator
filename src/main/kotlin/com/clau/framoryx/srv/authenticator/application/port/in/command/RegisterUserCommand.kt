package com.clau.framoryx.srv.authenticator.application.port.`in`.command

data class RegisterUserCommand(
    val name: String,
    val email: String,
    val document: String,
    val phone: String,
    val password: String,
) {
    override fun toString(): String = "RegisterUserCommand(name=$name)"
}
