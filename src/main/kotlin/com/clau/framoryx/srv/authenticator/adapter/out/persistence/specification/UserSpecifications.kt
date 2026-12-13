package com.clau.framoryx.srv.authenticator.adapter.out.persistence.specification

import com.clau.framoryx.srv.authenticator.adapter.out.persistence.entity.UserEntity
import com.clau.framoryx.srv.authenticator.application.port.out.criteria.InstantRange
import org.springframework.data.jpa.domain.Specification
import java.time.Instant
import java.util.Locale
import java.util.UUID

internal object UserSpecifications {
    private const val LIKE_ESCAPE = '\\'
    private val LIKE_SPECIAL_CHARACTERS = Regex("[\\\\%_]")

    fun idIn(ids: Collection<UUID>): Specification<UserEntity> = Specification { root, _, _ ->
        root.get<UUID>(UserEntity.ID).`in`(ids)
    }

    fun nameContains(term: String): Specification<UserEntity> = Specification { root, _, builder ->
        builder.like(
            builder.lower(root.get(UserEntity.NAME)),
            "%${term.lowercase(Locale.ROOT).escapeLike()}%",
            LIKE_ESCAPE,
        )
    }

    fun attributeEquals(attribute: String, value: String): Specification<UserEntity> = Specification { root, _, builder ->
        builder.equal(root.get<String>(attribute), value)
    }

    fun attributeIn(attribute: String, values: Collection<String>): Specification<UserEntity> = Specification { root, _, _ ->
        root.get<String>(attribute).`in`(values)
    }

    fun instantWithin(attribute: String, range: InstantRange): Specification<UserEntity> = Specification { root, _, builder ->
        val path = root.get<Instant>(attribute)
        val predicates = listOfNotNull(
            range.from?.let { builder.greaterThanOrEqualTo(path, it) },
            range.to?.let { builder.lessThanOrEqualTo(path, it) },
        )

        builder.and(*predicates.toTypedArray())
    }

    private fun String.escapeLike(): String = replace(LIKE_SPECIAL_CHARACTERS) { "$LIKE_ESCAPE${it.value}" }
}
