package com.oaknroast.backend.user.exception


class UserNotFoundException(id: Long) : RuntimeException("User with id $id not found") {
}