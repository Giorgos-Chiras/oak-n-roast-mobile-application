package com.oaknroast.backend.order.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class OrderController {

    @GetMapping("/orders/{id}")
  fun get(@PathVariable("id") id: Long): Any {
      return id
  }
}