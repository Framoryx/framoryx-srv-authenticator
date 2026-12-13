package com.clau.framoryx.srv.authenticator.common.validator

import com.clau.framoryx.srv.authenticator.common.constants.ONLY_NUMBERS_REGEX
import org.apache.commons.lang3.StringUtils

class PhoneValidator {

    companion object {
        fun validatePhoneNumber(number: String): Boolean {
            if(StringUtils.isBlank(number)) return false

            return number.matches(ONLY_NUMBERS_REGEX.toRegex()) && number.length == 11
        }
    }
}