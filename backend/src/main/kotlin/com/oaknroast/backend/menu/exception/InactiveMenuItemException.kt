package com.oaknroast.backend.menu.exception

class InactiveMenuItemException(name: String?) : RuntimeException("$name is unaivalable at the moment") {
}