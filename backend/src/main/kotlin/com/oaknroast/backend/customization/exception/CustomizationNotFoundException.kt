package com.oaknroast.backend.customization.exception

class CustomizationNotFoundException(id: Long) : RuntimeException("Customization with id $id not found") {

}