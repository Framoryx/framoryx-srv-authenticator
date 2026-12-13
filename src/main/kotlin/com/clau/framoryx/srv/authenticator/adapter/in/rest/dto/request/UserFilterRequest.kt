package com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.request

import com.clau.framoryx.srv.authenticator.application.pagination.SortDirection
import com.clau.framoryx.srv.authenticator.application.port.`in`.query.UserSortField
import com.clau.framoryx.srv.authenticator.domain.user.UserRole
import com.clau.framoryx.srv.authenticator.domain.user.UserStatus
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

@Schema(description = "Filtros e paginação da listagem de usuários.")
data class UserFilterRequest(
    @field:Size(max = 100, message = "Informe no máximo 100 identificadores")
    @field:Schema(description = "Identificadores dos usuários. Pode ser repetido.")
    val id: Set<UUID>? = null,

    @field:Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
    @field:Schema(description = "Trecho do nome, sem diferenciar maiúsculas.", example = "silva")
    val name: String? = null,

    @field:Size(max = 254, message = "O e-mail deve ter no máximo 254 caracteres")
    @field:Schema(description = "E-mail exato.", example = "maria.silva@example.com")
    val email: String? = null,

    @field:Size(max = 18, message = "O documento deve ter no máximo 18 caracteres")
    @field:Schema(description = "CPF ou CNPJ exato, com ou sem formatação.", example = "529.982.247-25")
    val document: String? = null,

    @field:Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres")
    @field:Schema(description = "Telefone exato, com ou sem formatação.", example = "(11) 91234-5678")
    val phone: String? = null,

    @field:Schema(description = "Situações aceitas. Pode ser repetido.")
    val status: Set<UserStatus>? = null,

    @field:Schema(description = "Perfis aceitos. Pode ser repetido.")
    val role: Set<UserRole>? = null,

    @field:Schema(description = "Criados a partir de (ISO-8601).", example = "2026-01-01T00:00:00Z")
    val createdFrom: Instant? = null,

    @field:Schema(description = "Criados até (ISO-8601).", example = "2026-12-31T23:59:59Z")
    val createdTo: Instant? = null,

    @field:Schema(description = "Atualizados a partir de (ISO-8601).")
    val updatedFrom: Instant? = null,

    @field:Schema(description = "Atualizados até (ISO-8601).")
    val updatedTo: Instant? = null,

    @field:Min(value = 0, message = "A página deve ser maior ou igual a zero")
    @field:Schema(description = "Página, iniciando em zero.", defaultValue = "0")
    val page: Int = 0,

    @field:Min(value = 1, message = "O tamanho da página deve ser no mínimo 1")
    @field:Max(value = 100, message = "O tamanho da página deve ser no máximo 100")
    @field:Schema(description = "Itens por página.", defaultValue = "20")
    val size: Int = 20,

    @field:Schema(description = "Campo de ordenação.", defaultValue = "CREATED_AT")
    val sortBy: UserSortField = UserSortField.CREATED_AT,

    @field:Schema(description = "Direção da ordenação.", defaultValue = "DESC")
    val direction: SortDirection = SortDirection.DESC,
) {
    override fun toString(): String =
        "UserFilterRequest(status=$status, role=$role, page=$page, size=$size, sortBy=$sortBy, direction=$direction)"
}
