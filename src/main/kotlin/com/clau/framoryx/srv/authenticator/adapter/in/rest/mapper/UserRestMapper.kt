package com.clau.framoryx.srv.authenticator.adapter.`in`.rest.mapper

import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.request.UserFilterRequest
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.request.UserRequest
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.response.PageResponse
import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.response.UserResponse
import com.clau.framoryx.srv.authenticator.application.pagination.PageResult
import com.clau.framoryx.srv.authenticator.application.port.`in`.command.RegisterUserCommand
import com.clau.framoryx.srv.authenticator.application.port.`in`.query.ListUsersQuery
import com.clau.framoryx.srv.authenticator.domain.user.UserDomain

fun UserRequest.toRegisterCommand(): RegisterUserCommand = RegisterUserCommand(
    name = name,
    email = email,
    document = document,
    phone = phone,
    password = password,
)

fun UserFilterRequest.toQuery(): ListUsersQuery = ListUsersQuery(
    ids = id.orEmpty(),
    name = name,
    email = email,
    document = document,
    phone = phone,
    statuses = status.orEmpty(),
    roles = role.orEmpty(),
    createdFrom = createdFrom,
    createdTo = createdTo,
    updatedFrom = updatedFrom,
    updatedTo = updatedTo,
    page = page,
    size = size,
    sortBy = sortBy,
    direction = direction,
)

fun UserDomain.toResponse(): UserResponse = UserResponse(
    id = id.value,
    name = name.value,
    email = email.value,
    document = document.toString(),
    phone = phone.toString(),
    status = status.name,
    role = role.name,
    createdAt = createdAt,
)

fun <T, R> PageResult<T>.toPageResponse(transform: (T) -> R): PageResponse<R> = PageResponse(
    content = content.map(transform),
    page = page,
    size = size,
    totalElements = totalElements,
    totalPages = totalPages,
    hasNext = hasNext,
)
