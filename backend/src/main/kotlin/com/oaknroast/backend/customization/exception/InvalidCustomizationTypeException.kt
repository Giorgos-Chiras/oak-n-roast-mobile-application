package com.oaknroast.backend.customization.exception

class InvalidCustomizationTypeException(type: String) : RuntimeException("No customization type found $type") {
}