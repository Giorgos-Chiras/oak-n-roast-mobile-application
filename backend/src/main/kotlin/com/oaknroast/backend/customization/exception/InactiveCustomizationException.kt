package com.oaknroast.backend.customization.exception

class InactiveCustomizationException(id: Long?) :  RuntimeException("Inactive customization with id: $id") {
}