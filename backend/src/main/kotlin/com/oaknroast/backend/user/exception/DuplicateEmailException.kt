package com.oaknroast.backend.user.exception

class DuplicateEmailException(email: String) : RuntimeException(
    "Email already registered: $email"
)