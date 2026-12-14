package com.clau.framoryx.srv.authenticator.infrastructure.config

import com.clau.framoryx.srv.authenticator.application.annotation.UseCase
import com.clau.framoryx.srv.authenticator.application.port.`in`.FindUserUseCase
import com.clau.framoryx.srv.authenticator.application.port.`in`.ListUsersUseCase
import com.clau.framoryx.srv.authenticator.application.port.`in`.RegisterUserUseCase
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationContext
import kotlin.test.Test
import kotlin.test.assertEquals

@SpringBootTest
class UseCaseConfigurationTest {

    @Autowired
    private lateinit var context: ApplicationContext

    @Test
    fun `registers every use case annotated class as a bean`() {
        val useCaseBeans = context.getBeansWithAnnotation(UseCase::class.java)

        assertEquals(3, useCaseBeans.size)
        context.getBean(RegisterUserUseCase::class.java)
        context.getBean(FindUserUseCase::class.java)
        context.getBean(ListUsersUseCase::class.java)
    }
}
