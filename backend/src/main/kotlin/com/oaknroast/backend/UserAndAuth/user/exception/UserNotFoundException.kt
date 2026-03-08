package com.oaknroast.backend.UserAndAuth.user.exception


class UserNotFoundException(id: Long) : RuntimeException("User with id $id not found") {
}