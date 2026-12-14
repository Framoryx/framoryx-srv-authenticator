package com.clau.framoryx.srv.authenticator.infrastructure.crypto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@Validated
@ConfigurationProperties(prefix = "framoryx.security.crypto")
data class CryptoProperties(
    @field:NotBlank
    val activeKeyId: String,
    @field:NotEmpty
    val encryptionKeys: Map<String, String>,
    @field:NotBlank
    val blindIndexKey: String,
) {
    override fun toString(): String = "CryptoProperties(activeKeyId=$activeKeyId, keyIds=${encryptionKeys.keys})"
}
