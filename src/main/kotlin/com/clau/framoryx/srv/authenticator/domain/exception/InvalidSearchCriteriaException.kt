package com.clau.framoryx.srv.authenticator.domain.exception

class InvalidSearchCriteriaException(
    details: String,
) : DomainException(
    code = "INVALID_SEARCH_CRITERIA",
    details = details,
)
