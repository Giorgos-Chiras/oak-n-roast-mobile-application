package com.oaknroast.backend.menu.exception

class InactiveMenuItemException(id: Long?) : RuntimeException("Inactive menu item with id: $id") {
}