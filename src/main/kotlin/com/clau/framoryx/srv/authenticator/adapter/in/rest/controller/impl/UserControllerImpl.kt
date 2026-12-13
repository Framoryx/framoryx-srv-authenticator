package com.clau.framoryx.srv.authenticator.adapter.`in`.rest.controller.impl

import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.controller.IUserController
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.request.UserFilterRequest
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.request.UserRequest
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.response.PageResponse
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.response.UserResponse
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.mapper.toPageResponse
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.mapper.toQuery
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.mapper.toRegisterCommand
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.mapper.toResponse
import com.clau.framoryx.srv.authenticator.adapter.`in`.security.AuthenticatedUser
import com.clau.framoryx.srv.authenticator.application.port.`in`.FindUserUseCase
import com.clau.framoryx.srv.authenticator.application.port.`in`.ListUsersUseCase
import com.clau.framoryx.srv.authenticator.application.port.`in`.RegisterUserUseCase
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder

@RestController
class UserControllerImpl(
    private val registerUserUseCase: RegisterUserUseCase,
    private val findUserUseCase: FindUserUseCase,
    private val listUsersUseCase: ListUsersUseCase,
) : IUserController {

    override fun register(request: UserRequest): ResponseEntity<UserResponse> {
        val response = registerUserUseCase.register(request.toRegisterCommand()).toResponse()
        val location = ServletUriComponentsBuilder.fromCurrentContextPath()
            .path(CURRENT_USER_PATH)
            .build()
            .toUri()

        return ResponseEntity.created(location).body(response)
    }

    override fun me(principal: AuthenticatedUser): ResponseEntity<UserResponse> =
        ResponseEntity.ok(findUserUseCase.findById(principal.id).toResponse())

    override fun list(filter: UserFilterRequest): ResponseEntity<PageResponse<UserResponse>> =
        ResponseEntity.ok(listUsersUseCase.list(filter.toQuery()).toPageResponse { it.toResponse() })

    companion object {
        private const val CURRENT_USER_PATH = "/users/me"
    }
}
