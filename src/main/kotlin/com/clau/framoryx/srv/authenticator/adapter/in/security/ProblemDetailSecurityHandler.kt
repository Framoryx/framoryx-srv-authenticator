package com.clau.framoryx.srv.authenticator.adapter.`in`.security

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import java.net.URI

@Component
class ProblemDetailSecurityHandler(
    private val jsonMapper: JsonMapper,
) : AuthenticationEntryPoint, AccessDeniedHandler {

    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException,
    ) {
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, BASIC_CHALLENGE)
        response.writeProblem(request, HttpStatus.UNAUTHORIZED, "Autenticação necessária.", "UNAUTHORIZED")
    }

    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException,
    ) {
        response.writeProblem(request, HttpStatus.FORBIDDEN, "Acesso negado.", "ACCESS_DENIED")
    }

    private fun HttpServletResponse.writeProblem(
        request: HttpServletRequest,
        status: HttpStatus,
        detail: String,
        code: String,
    ) {
        val problem = ProblemDetail.forStatusAndDetail(status, detail).apply {
            instance = URI.create(request.requestURI)
            setProperty(CODE_PROPERTY, code)
        }

        this.status = status.value()
        contentType = MediaType.APPLICATION_PROBLEM_JSON_VALUE
        characterEncoding = Charsets.UTF_8.name()
        jsonMapper.writeValue(outputStream, problem)
    }

    companion object {
        private const val CODE_PROPERTY = "code"
        private const val BASIC_CHALLENGE = "Basic realm=\"framoryx\""
    }
}
