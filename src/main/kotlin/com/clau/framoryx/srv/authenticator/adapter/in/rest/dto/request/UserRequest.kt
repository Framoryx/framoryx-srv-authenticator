package com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.request

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "Request utilizada para operações com usuários.")
data class UserRequest(
    @field:NotBlank(message = "E-mail é obrigatório")
    @field:Email(message = "O e-mail está inválido")
    @field:Size(max = 254, message = "O e-mail deve ter no máximo 254 caracteres")
    @field:Schema(description = "E-mail do usuário.", example = "maria.silva@example.com")
    val email: String,

    @field:NotBlank(message = "O nome do usuário é obrigatório")
    @field:Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
    @field:Schema(description = "Nome completo do usuário.", example = "Maria Silva")
    val name: String,

    @field:NotBlank(message = "O documento é obrigatório")
    @field:Size(max = 18, message = "O documento deve ter no máximo 18 caracteres")
    @field:Schema(description = "CPF ou CNPJ, com ou sem formatação.", example = "529.982.247-25")
    val document: String,

    @field:NotBlank(message = "O telefone é obrigatório")
    @field:Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres")
    @field:Schema(description = "Celular com DDD.", example = "(11) 91234-5678")
    val phone: String,

    @field:NotBlank(message = "A senha é obrigatória")
    @field:Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres")
    @field:Schema(
        description = "Senha com letra maiúscula, minúscula, número e caractere especial.",
        example = "Senha@Forte123",
        accessMode = Schema.AccessMode.WRITE_ONLY,
    )
    val password: String,
) {
    override fun toString(): String = "UserRequest(name=$name)"
}
