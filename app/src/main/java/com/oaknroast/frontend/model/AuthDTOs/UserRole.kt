package com.oaknroast.frontend.model.AuthDTOs

enum class UserRole {
    CUSTOMER,
    CASHIER,
    ADMIN
}

fun String?.toUserRole(): UserRole {
    return when (this?.uppercase()) {
        "ADMIN" -> UserRole.ADMIN
        "CASHIER" -> UserRole.CASHIER
        else -> UserRole.CUSTOMER
    }
}