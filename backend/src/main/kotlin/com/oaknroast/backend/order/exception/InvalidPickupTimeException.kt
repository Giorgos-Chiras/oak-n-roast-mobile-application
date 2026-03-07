package com.oaknroast.backend.order.exception

class InvalidPickupTimeException :  RuntimeException("Pickup time must be between 10 and 60 minutes") {
}