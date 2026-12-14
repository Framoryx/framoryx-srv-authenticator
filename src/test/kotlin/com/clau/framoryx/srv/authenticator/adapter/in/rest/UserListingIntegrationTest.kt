package com.clau.framoryx.srv.authenticator.adapter.`in`.rest

import com.clau.framoryx.srv.authenticator.support.UserFixtures
import org.hamcrest.Matchers.contains
import org.hamcrest.Matchers.containsInAnyOrder
import org.hamcrest.Matchers.hasItem
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockHttpServletRequestDsl
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.sql.Timestamp
import java.time.Instant
import java.util.Base64

@SpringBootTest
@AutoConfigureMockMvc
class UserListingIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    private data class Seed(val name: String, val email: String, val document: String, val phone: String)

    private val admin = Seed("Ana Admin", "ana.admin@example.com", "52998224725", "11911111111")
    private val maria = Seed("Maria Silva", "maria.silva@example.com", "11144477735", "11922222222")
    private val joao = Seed("João Silva", "joao.silva@example.com", "39053344705", "21933333333")
    private val empresa = Seed("Empresa 100%_Real", "contato@empresa.com", UserFixtures.VALID_CNPJ, "31944444444")

    @BeforeEach
    fun seed() {
        jdbcTemplate.update("DELETE FROM users")
        listOf(admin, maria, joao, empresa).forEach(::register)
        jdbcTemplate.update("UPDATE users SET role = 'ADMIN' WHERE name = ?", admin.name)
        jdbcTemplate.update("UPDATE users SET status = 'INACTIVE' WHERE name = ?", joao.name)
        setCreatedAt(admin, "2026-01-10T00:00:00Z")
        setCreatedAt(maria, "2026-03-10T00:00:00Z")
        setCreatedAt(joao, "2026-06-10T00:00:00Z")
        setCreatedAt(empresa, "2026-09-10T00:00:00Z")
    }

    private fun register(seed: Seed) {
        mockMvc.post("/users") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {"name": "${seed.name}", "email": "${seed.email}", "document": "${seed.document}",
                 "phone": "${seed.phone}", "password": "${UserFixtures.VALID_PASSWORD}"}
            """.trimIndent()
        }.andExpect { status { isCreated() } }
    }

    private fun setCreatedAt(seed: Seed, instant: String) {
        val timestamp = Timestamp.from(Instant.parse(instant))
        jdbcTemplate.update("UPDATE users SET created_at = ?, updated_at = ? WHERE name = ?", timestamp, timestamp, seed.name)
    }

    private fun credentials(seed: Seed): String =
        "Basic " + Base64.getEncoder().encodeToString("${seed.email}:${UserFixtures.VALID_PASSWORD}".toByteArray())

    private fun listAs(seed: Seed?, configure: MockHttpServletRequestDsl.() -> Unit = {}): ResultActionsDsl =
        mockMvc.get("/users") {
            seed?.let { header(HttpHeaders.AUTHORIZATION, credentials(it)) }
            configure()
        }

    @Test
    fun `only admins can list users`() {
        listAs(null).andExpect { status { isUnauthorized() } }
        listAs(maria).andExpect {
            status { isForbidden() }
            jsonPath("$.code") { value("ACCESS_DENIED") }
        }
        listAs(admin).andExpect {
            status { isOk() }
            jsonPath("$.totalElements") { value(4) }
            jsonPath("$.content[0].name") { value(empresa.name) }
            jsonPath("$.content[0].document") { value("************81") }
        }
    }

    @Test
    fun `filters by name ignoring case and treating wildcards literally`() {
        listAs(admin) { param("name", "SILVA") }.andExpect {
            jsonPath("$.content[*].name") { value(containsInAnyOrder(maria.name, joao.name)) }
        }
        listAs(admin) { param("name", "100%_") }.andExpect {
            jsonPath("$.content[*].name") { value(contains(empresa.name)) }
        }
        listAs(admin) { param("name", "%") }.andExpect {
            jsonPath("$.content[*].name") { value(contains(empresa.name)) }
        }
    }

    @Test
    fun `filters by exact protected fields`() {
        listAs(admin) { param("email", "MARIA.SILVA@example.com") }.andExpect {
            jsonPath("$.content[*].name") { value(contains(maria.name)) }
        }
        listAs(admin) { param("document", "390.533.447-05") }.andExpect {
            jsonPath("$.content[*].name") { value(contains(joao.name)) }
        }
        listAs(admin) { param("phone", "(31) 94444-4444") }.andExpect {
            jsonPath("$.content[*].name") { value(contains(empresa.name)) }
        }
    }

    @Test
    fun `filters by status, role, ids and date ranges`() {
        listAs(admin) { param("status", "INACTIVE") }.andExpect {
            jsonPath("$.content[*].name") { value(contains(joao.name)) }
        }
        listAs(admin) { param("role", "ADMIN") }.andExpect {
            jsonPath("$.content[*].name") { value(contains(admin.name)) }
        }
        listAs(admin) {
            param("createdFrom", "2026-02-01T00:00:00Z")
            param("createdTo", "2026-07-01T00:00:00Z")
        }.andExpect {
            jsonPath("$.content[*].name") { value(containsInAnyOrder(maria.name, joao.name)) }
        }
        listAs(admin) { param("updatedFrom", "2026-08-01T00:00:00Z") }.andExpect {
            jsonPath("$.content[*].name") { value(contains(empresa.name)) }
        }
        listAs(admin) {
            param("updatedTo", "2026-02-01T00:00:00Z")
            param("status", "ACTIVE", "INACTIVE")
            param("role", "USER", "ADMIN")
        }.andExpect {
            jsonPath("$.content[*].name") { value(contains(admin.name)) }
        }

        val mariaId = jdbcTemplate.queryForObject("SELECT id FROM users WHERE name = ?", String::class.java, maria.name)
        listAs(admin) { param("id", mariaId!!) }.andExpect {
            jsonPath("$.content[*].name") { value(contains(maria.name)) }
        }
    }

    @Test
    fun `paginates and sorts`() {
        listAs(admin) {
            param("sortBy", "NAME")
            param("direction", "ASC")
            param("size", "2")
            param("page", "1")
        }.andExpect {
            status { isOk() }
            jsonPath("$.content[*].name") { value(contains(joao.name, maria.name)) }
            jsonPath("$.page") { value(1) }
            jsonPath("$.size") { value(2) }
            jsonPath("$.totalElements") { value(4) }
            jsonPath("$.totalPages") { value(2) }
            jsonPath("$.hasNext") { value(false) }
        }
    }

    @Test
    fun `rejects invalid filters`() {
        listAs(admin) { param("size", "101") }.andExpect {
            status { isBadRequest() }
            jsonPath("$.errors[*].field") { value(hasItem("size")) }
        }
        listAs(admin) { param("status", "UNKNOWN") }.andExpect {
            status { isBadRequest() }
            jsonPath("$.errors[*].message") { value(hasItem("Valor inválido.")) }
        }
        listAs(admin) {
            param("createdFrom", "2026-12-01T00:00:00Z")
            param("createdTo", "2026-01-01T00:00:00Z")
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.code") { value("INVALID_SEARCH_CRITERIA") }
        }
        listAs(admin) { param("document", "123") }.andExpect {
            status { isBadRequest() }
            jsonPath("$.code") { value("DOCUMENT_ERROR") }
        }
    }
}
