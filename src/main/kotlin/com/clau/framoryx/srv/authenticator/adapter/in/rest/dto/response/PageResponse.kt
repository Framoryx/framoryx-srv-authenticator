package com.clau.framoryx.srv.authenticator.adapter.`in`.rest.dto.response

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Página de resultados.")
data class PageResponse<T>(
    val content: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val hasNext: Boolean,
)
