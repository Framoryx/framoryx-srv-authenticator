package com.clau.framoryx.srv.authenticator.infrastructure.config

import com.clau.framoryx.srv.authenticator.adapter.`in`.rest.controller.IUserController
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfiguration {

    @Bean
    fun openApi(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("Framoryx Authenticator")
                .description("Serviço de cadastro e autenticação de usuários.")
                .version("v1"),
        )
        .components(
            Components().addSecuritySchemes(
                IUserController.OPEN_API_BASIC_AUTH,
                SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic"),
            ),
        )
}
