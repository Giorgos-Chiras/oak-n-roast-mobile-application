package com.oaknroast.backend.order.validator

import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class OrderValidator {

    internal fun validatePickupTime(time: LocalDateTime?) {

        val now = LocalDateTime.now()
        now.plusMinutes(9)
        now.plusMinutes(61)
//        if (time != null) {
//            if (time.isBefore(minTime) || time.isAfter(maxTime)) {
//                throw InvalidPickupTimeException()
//            }
//        }

    }
}