package com.oaknroast.backend.user.Controller

import com.oaknroast.backend.services.CurrentUserService
import com.oaknroast.backend.user.DTO.*
import com.oaknroast.backend.user.Service.UserService
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/users")
class UserController(
    private val userService: UserService,
    private val currentUserService: CurrentUserService,
) {

    @PostMapping
    fun createUser(@RequestBody request: CreateUserRequest): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(userService.createUser(request))
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{userId}")
    fun getUserById(@PathVariable userId: Long): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(userService.getUserById(userId))
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    fun getAllUsers(): ResponseEntity<List<UserResponse>> {
        return ResponseEntity.ok(userService.getAllUsers())
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}")
    fun updateUser(
        @PathVariable userId: Long,
        @RequestBody request: UpdateUserRequest
    ): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(userService.updateUser(userId, request))
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{userId}/disable")
    fun disableUser(@PathVariable userId: Long): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(userService.disableUser(userId))
    }

    @PreAuthorize("hasAnyRole('CASHIER','ADMIN')")
    @GetMapping("/by-phone")
    fun getUserByPhoneNumber(
        @RequestParam phoneNumber: String
    ): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(userService.getUserByPhoneNumber(phoneNumber))
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER','ADMIN')")
    @GetMapping("/exists/phone")
    fun existsByPhoneNumber(
        @RequestParam phoneNumber: String
    ): ResponseEntity<UserExistsResponse> {
        return ResponseEntity.ok(userService.userExistsByPhoneNumber(phoneNumber))
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER','ADMIN')")
    @GetMapping("/exists/email")
    fun existsByEmail(
        @RequestParam email: String
    ): ResponseEntity<UserExistsResponse> {
        return ResponseEntity.ok(userService.userExistsByEmail(email))
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER','ADMIN')")
    @GetMapping("/me")
    fun getMe(): ResponseEntity<UserResponse> {
        val userId = currentUserService.getCurrentUserId()
        return ResponseEntity.ok(userService.getCurrentUser(userId))
    }

    //TODO: Ensure custome can only
    @PreAuthorize("hasAnyRole('CUSTOMER','CASHIER','ADMIN')")
    @PatchMapping
    fun updateMe(
        @RequestBody request: UpdateCurrentUserRequest
    ): ResponseEntity<UserResponse> {
        val userId = currentUserService.getCurrentUserId()
        return ResponseEntity.ok(userService.updateCurrentUser(userId, request))
    }
}