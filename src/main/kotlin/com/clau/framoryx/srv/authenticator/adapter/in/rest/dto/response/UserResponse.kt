package com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.response

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

@Schema(description = "Dados públicos do usuário, com informações sensíveis mascaradas.")
data class UserResponse(
    @field:Schema(description = "Identificador do usuário.")
    val id: UUID,
    @field:Schema(description = "Nome completo.", example = "Maria Silva")
    val name: String,
    @field:Schema(description = "E-mail.", example = "maria.silva@example.com")
    val email: String,
    @field:Schema(description = "Documento mascarado.", example = "*********25")
    val document: String,
    @field:Schema(description = "Telefone mascarado.", example = "*******5678")
    val phone: String,
    @field:Schema(description = "Situação do usuário.", example = "ACTIVE")
    val status: String,
    @field:Schema(description = "Perfil do usuário.", example = "USER")
    val role: String,
    @field:Schema(description = "Data de criação.")
    val createdAt: Instant,
)
