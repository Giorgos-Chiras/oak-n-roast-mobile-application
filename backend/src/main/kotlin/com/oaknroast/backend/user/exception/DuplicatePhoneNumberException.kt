package com.oaknroast.backend.user.exception

class DuplicatePhoneNumberException(phoneNumber: String) : RuntimeException(
    "Phone number already registered: $phoneNumber"
)