package com.clau.framoryx.srv.authenticator.adapter.`in`.security

import com.clau.framoryx.srv.authenticator.domain.user.UserDomain
import com.clau.framoryx.srv.authenticator.domain.user.vo.UserID
import org.springframework.security.core.CredentialsContainer
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

class AuthenticatedUser private constructor(
    val id: UserID,
    private var passwordHash: String?,
    private val enabled: Boolean,
    private val authorities: List<GrantedAuthority>,
) : UserDetails, CredentialsContainer {

    override fun getUsername(): String = id.toString()

    override fun getPassword(): String? = passwordHash

    override fun getAuthorities(): Collection<GrantedAuthority> = authorities

    override fun isEnabled(): Boolean = enabled

    override fun eraseCredentials() {
        passwordHash = null
    }

    override fun toString(): String = "AuthenticatedUser(id=$id)"

    companion object {
        private const val ROLE_PREFIX = "ROLE_"

        fun from(user: UserDomain): AuthenticatedUser = AuthenticatedUser(
            id = user.id,
            passwordHash = user.passwordHash.value,
            enabled = user.isActive,
            authorities = listOf(SimpleGrantedAuthority(ROLE_PREFIX + user.role.name)),
        )
    }
}
