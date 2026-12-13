package com.clau.framoryx.srv.authenticator.adapter.`in`.rest.controller

import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.request.UserFilterRequest
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.request.UserRequest
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.response.PageResponse
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.response.UserResponse
import com.clau.framoryx.srv.authenticator.adapter.`in`.security.AuthenticatedUser
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springdoc.core.annotations.ParameterObject
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping

@Tag(name = "Usuários", description = "Cadastro, consulta e listagem de usuários.")
@RequestMapping("/users")
interface IUserController {

    @Operation(summary = "Cadastra um novo usuário")
    @ApiResponses(
        ApiResponse(responseCode = "201", description = "Usuário cadastrado."),
        ApiResponse(responseCode = "400", description = "Dados inválidos."),
        ApiResponse(responseCode = "409", description = "Usuário já cadastrado."),
    )
    @PostMapping(consumes = [MediaType.APPLICATION_JSON_VALUE], produces = [MediaType.APPLICATION_JSON_VALUE])
    fun register(@Valid @RequestBody request: UserRequest): ResponseEntity<UserResponse>

    @Operation(
        summary = "Consulta o usuário autenticado",
        security = [SecurityRequirement(name = OPEN_API_BASIC_AUTH)],
    )
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Usuário autenticado."),
        ApiResponse(responseCode = "401", description = "Não autenticado."),
    )
    @GetMapping("/me", produces = [MediaType.APPLICATION_JSON_VALUE])
    fun me(@Parameter(hidden = true) @AuthenticationPrincipal principal: AuthenticatedUser): ResponseEntity<UserResponse>

    @Operation(
        summary = "Lista usuários com filtros e paginação",
        description = "Disponível apenas para administradores. E-mail, documento e telefone são filtros exatos.",
        security = [SecurityRequirement(name = OPEN_API_BASIC_AUTH)],
    )
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Página de usuários."),
        ApiResponse(responseCode = "400", description = "Filtros inválidos."),
        ApiResponse(responseCode = "401", description = "Não autenticado."),
        ApiResponse(responseCode = "403", description = "Usuário sem perfil de administrador."),
    )
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    fun list(@ParameterObject @Valid filter: UserFilterRequest): ResponseEntity<PageResponse<UserResponse>>

    companion object {
        const val OPEN_API_BASIC_AUTH = "basicAuth"
    }
}
