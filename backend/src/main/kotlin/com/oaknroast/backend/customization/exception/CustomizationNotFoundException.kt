package com.oaknroast.backend.customization.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.NOT_FOUND)
class CustomizationNotFoundException(id: Long) : RuntimeException("Customization with id $id not found") {

}