package com.oaknroast.backend.user.exception

class UserNotFoundException : RuntimeException {

    constructor(message: String) : super(message)

    constructor(id: Long) : super("User $id not found")
}