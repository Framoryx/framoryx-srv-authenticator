package com.clau.framoryx.srv.authenticator.adapter.`in`.rest

import com.clau.framoryx.srv.authenticator.support.UserFixtures
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.hasItem
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.util.Base64
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @BeforeEach
    fun cleanDatabase() {
        jdbcTemplate.update("DELETE FROM users")
    }

    private fun registrationBody(
        email: String = "maria.silva@example.com",
        document: String = "529.982.247-25",
        password: String = UserFixtures.VALID_PASSWORD,
    ) = """
        {
          "name": "Maria Silva",
          "email": "$email",
          "document": "$document",
          "phone": "(11) 91234-5678",
          "password": "$password"
        }
    """.trimIndent()

    private fun register(body: String = registrationBody()) = mockMvc.post("/users") {
        contentType = MediaType.APPLICATION_JSON
        content = body
    }

    private fun basicAuth(user: String, password: String): String =
        "Basic " + Base64.getEncoder().encodeToString("$user:$password".toByteArray())

    @Test
    fun `registers user returning masked sensitive data`() {
        register().andExpect {
            status { isCreated() }
            header { string(HttpHeaders.LOCATION, containsString("/users/me")) }
            jsonPath("$.email") { value("maria.silva@example.com") }
            jsonPath("$.document") { value("*********25") }
            jsonPath("$.phone") { value("*******5678") }
            jsonPath("$.status") { value("ACTIVE") }
            jsonPath("$.password") { doesNotExist() }
        }
    }

    @Test
    fun `stores sensitive data encrypted and password hashed`() {
        register().andExpect { status { isCreated() } }

        val row = jdbcTemplate.queryForMap("SELECT * FROM users")
        val storedValues = row.values.joinToString("|")

        assertFalse(storedValues.contains("maria.silva@example.com"))
        assertFalse(storedValues.contains(UserFixtures.VALID_CPF))
        assertFalse(storedValues.contains(UserFixtures.VALID_PHONE))
        assertFalse(storedValues.contains(UserFixtures.VALID_PASSWORD))
        assertTrue(row["password_hash"].toString().startsWith("{bcrypt}"))
        assertTrue(row["email_ciphertext"].toString().startsWith("test-v1:"))
    }

    @Test
    fun `rejects duplicated registration with conflict`() {
        register().andExpect { status { isCreated() } }

        register(registrationBody(email = "MARIA.SILVA@example.com", document = UserFixtures.VALID_CNPJ)).andExpect {
            status { isConflict() }
            jsonPath("$.code") { value("USER_ALREADY_EXISTS") }
        }
    }

    @Test
    fun `rejects invalid payloads`() {
        register(registrationBody(email = "invalido")).andExpect {
            status { isBadRequest() }
            jsonPath("$.code") { value("VALIDATION_ERROR") }
            jsonPath("$.errors[*].field") { value(hasItem("email")) }
        }

        register(registrationBody(document = "11111111111")).andExpect {
            status { isBadRequest() }
            jsonPath("$.code") { value("DOCUMENT_ERROR") }
        }

        register(registrationBody(password = "semEspecial123")).andExpect {
            status { isBadRequest() }
            jsonPath("$.code") { value("PASSWORD_ERROR") }
        }

        register("{").andExpect { status { isBadRequest() } }
    }

    @Test
    fun `returns authenticated user with basic credentials`() {
        register().andExpect { status { isCreated() } }

        mockMvc.get("/users/me") {
            header(HttpHeaders.AUTHORIZATION, basicAuth("Maria.Silva@example.com", UserFixtures.VALID_PASSWORD))
        }.andExpect {
            status { isOk() }
            jsonPath("$.email") { value("maria.silva@example.com") }
        }
    }

    @Test
    fun `denies access without valid credentials`() {
        register().andExpect { status { isCreated() } }

        mockMvc.get("/users/me").andExpect {
            status { isUnauthorized() }
            header { string(HttpHeaders.WWW_AUTHENTICATE, containsString("Basic")) }
            jsonPath("$.code") { value("UNAUTHORIZED") }
        }
        mockMvc.get("/users/me") {
            header(HttpHeaders.AUTHORIZATION, basicAuth("maria.silva@example.com", "Errada@123"))
        }.andExpect { status { isUnauthorized() } }
        mockMvc.get("/users/me") {
            header(HttpHeaders.AUTHORIZATION, basicAuth("nao-e-email", UserFixtures.VALID_PASSWORD))
        }.andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `exposes openapi documentation without authentication`() {
        mockMvc.get("/v3/api-docs").andExpect {
            status { isOk() }
            jsonPath("$.paths['/users'].post") { exists() }
            jsonPath("$.paths['/users'].get.parameters[*].name") { value(hasItem("createdFrom")) }
            jsonPath("$.paths['/users'].get.parameters[*].name") { value(hasItem("sortBy")) }
            jsonPath("$.components.securitySchemes.basicAuth.scheme") { value("basic") }
        }
        mockMvc.get("/swagger-ui/index.html").andExpect { status { isOk() } }
    }
}
