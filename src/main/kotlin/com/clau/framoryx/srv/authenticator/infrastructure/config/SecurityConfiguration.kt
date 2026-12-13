package com.clau.framoryx.srv.authenticator.infrastructure.config

import com.clau.framoryx.srv.authenticator.adapter.`in`.security.ProblemDetailSecurityHandler
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.factory.PasswordEncoderFactories
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfiguration {

    @Bean
    fun securityFilterChain(
        http: HttpSecurity,
        problemDetailSecurityHandler: ProblemDetailSecurityHandler,
    ): SecurityFilterChain {
        http {
            csrf { disable() }
            sessionManagement { sessionCreationPolicy = SessionCreationPolicy.STATELESS }
            authorizeHttpRequests {
                OPEN_API_PATHS.forEach { authorize(it, permitAll) }
                authorize(HttpMethod.POST, USERS_PATH, permitAll)
                authorize(HttpMethod.GET, USERS_PATH, hasRole(ADMIN_ROLE))
                authorize(ERROR_PATH, permitAll)
                authorize(anyRequest, authenticated)
            }
            httpBasic { authenticationEntryPoint = problemDetailSecurityHandler }
            exceptionHandling {
                authenticationEntryPoint = problemDetailSecurityHandler
                accessDeniedHandler = problemDetailSecurityHandler
            }
        }

        return http.build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder()

    companion object {
        private const val USERS_PATH = "/users"
        private const val ADMIN_ROLE = "ADMIN"
        private const val ERROR_PATH = "/error"
        private val OPEN_API_PATHS = listOf("/v3/api-docs", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**")
    }
}
