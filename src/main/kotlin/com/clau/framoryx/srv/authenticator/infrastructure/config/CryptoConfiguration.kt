package com.clau.framoryx.srv.authenticator.infrastructure.config

import com.clau.framoryx.srv.authenticator.infrastructure.crypto.AesGcmDataCipher
import com.clau.framoryx.srv.authenticator.infrastructure.crypto.BlindIndexer
import com.clau.framoryx.srv.authenticator.infrastructure.crypto.CryptoProperties
import com.clau.framoryx.srv.authenticator.infrastructure.crypto.DataCipher
import com.clau.framoryx.srv.authenticator.infrastructure.crypto.HmacBlindIndexer
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@EnableConfigurationProperties(CryptoProperties::class)
class CryptoConfiguration {

    @Bean
    fun dataCipher(properties: CryptoProperties): DataCipher = AesGcmDataCipher.from(properties)

    @Bean
    fun blindIndexer(properties: CryptoProperties): BlindIndexer = HmacBlindIndexer.from(properties)
}
