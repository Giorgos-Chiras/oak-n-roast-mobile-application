package com.oaknroast.backend.order.exception

class InvalidStatusException(status: String) : Exception("Invalid status: $status") {
}