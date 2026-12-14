package com.clau.framoryx.srv.authenticator.infrastructure.crypto

import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class AesGcmDataCipher private constructor(
    private val keys: Map<String, SecretKey>,
    private val activeKeyId: String,
) : DataCipher {

    override fun encrypt(plaintext: String, context: String): String {
        val iv = ByteArray(IV_LENGTH_BYTES).also(secureRandom::nextBytes)
        val cipher = newCipher(Cipher.ENCRYPT_MODE, keys.getValue(activeKeyId), iv, context)
        val encrypted = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        val payload = ByteBuffer.allocate(iv.size + encrypted.size)
            .put(iv)
            .put(encrypted)
            .array()

        return "$activeKeyId$SEPARATOR${base64Encoder.encodeToString(payload)}"
    }

    override fun decrypt(ciphertext: String, context: String): String {
        val keyId = ciphertext.substringBefore(SEPARATOR, missingDelimiterValue = "")
        val key = keys[keyId] ?: throw DataProtectionException("Chave de criptografia desconhecida.")

        return try {
            val payload = base64Decoder.decode(ciphertext.substringAfter(SEPARATOR))
            val iv = payload.copyOfRange(0, IV_LENGTH_BYTES)
            val encrypted = payload.copyOfRange(IV_LENGTH_BYTES, payload.size)

            newCipher(Cipher.DECRYPT_MODE, key, iv, context)
                .doFinal(encrypted)
                .toString(Charsets.UTF_8)
        } catch (exception: GeneralSecurityException) {
            throw DataProtectionException("Falha ao descriptografar dado protegido.", exception)
        } catch (exception: IllegalArgumentException) {
            throw DataProtectionException("Dado protegido em formato inválido.", exception)
        } catch (exception: IndexOutOfBoundsException) {
            throw DataProtectionException("Dado protegido em formato inválido.", exception)
        }
    }

    private fun newCipher(mode: Int, key: SecretKey, iv: ByteArray, context: String): Cipher =
        Cipher.getInstance(TRANSFORMATION).apply {
            init(mode, key, GCMParameterSpec(TAG_LENGTH_BITS, iv))
            updateAAD(context.toByteArray(Charsets.UTF_8))
        }

    companion object {
        private const val ALGORITHM = "AES"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_LENGTH_BYTES = 32
        private const val IV_LENGTH_BYTES = 12
        private const val TAG_LENGTH_BITS = 128
        private const val SEPARATOR = ':'

        private val secureRandom = SecureRandom()
        private val base64Encoder = Base64.getEncoder()
        private val base64Decoder = Base64.getDecoder()

        fun from(properties: CryptoProperties): AesGcmDataCipher {
            val keys = properties.encryptionKeys.mapValues { (keyId, encodedKey) ->
                if (keyId.isBlank() || SEPARATOR in keyId) {
                    throw DataProtectionException("O identificador da chave não pode ser vazio nem conter '$SEPARATOR'.")
                }
                val keyBytes = encodedKey.decodeKey(keyId, KEY_LENGTH_BYTES)
                if (keyBytes.size != KEY_LENGTH_BYTES) {
                    throw DataProtectionException("A chave '$keyId' deve ter exatamente $KEY_LENGTH_BYTES bytes.")
                }
                SecretKeySpec(keyBytes, ALGORITHM)
            }

            if (properties.activeKeyId !in keys) {
                throw DataProtectionException("A chave ativa '${properties.activeKeyId}' não foi configurada.")
            }

            return AesGcmDataCipher(keys, properties.activeKeyId)
        }
    }
}
