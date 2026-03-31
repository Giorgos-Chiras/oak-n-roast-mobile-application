package com.oaknroast.backend.customization.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.BAD_REQUEST)
class InactiveCustomizationException(id: Long?) :  RuntimeException("Inactive customization with id: $id") {
}