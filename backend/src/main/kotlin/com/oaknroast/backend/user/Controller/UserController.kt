package com.oaknroast.backend.user.Controller

import com.oaknroast.backend.services.CurrentUserService
import com.oaknroast.backend.user.DTO.CreateUserRequest
import com.oaknroast.backend.user.DTO.UpdateCurrentUserRequest
import com.oaknroast.backend.user.DTO.UpdateUserRequest
import com.oaknroast.backend.user.DTO.UserExistsResponse
import com.oaknroast.backend.user.DTO.UserResponse
import com.oaknroast.backend.user.Service.UserService
import com.oaknroast.backend.user.repository.UserRepository
import org.springframework.http.ResponseEntity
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

    @GetMapping("/{userId}")
    fun getUserById(@PathVariable userId: Long): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(userService.getUserById(userId))
    }

    @GetMapping
    fun getAllUsers(): ResponseEntity<List<UserResponse>> {
        return ResponseEntity.ok(userService.getAllUsers())
    }

    @PutMapping("/{userId}")
    fun updateUser(
        @PathVariable userId: Long,
        @RequestBody request: UpdateUserRequest
    ): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(userService.updateUser(userId, request))
    }

    @PatchMapping("/{userId}/disable")
    fun disableUser(@PathVariable userId: Long): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(userService.disableUser(userId))
    }

    @GetMapping("/by-phone")
    fun getUserByPhoneNumber(
        @RequestParam phoneNumber: String
    ): ResponseEntity<UserResponse> {
        return ResponseEntity.ok(userService.getUserByPhoneNumber(phoneNumber))
    }

    @GetMapping("/exists/phone")
    fun existsByPhoneNumber(
        @RequestParam phoneNumber: String
    ): ResponseEntity<UserExistsResponse> {
        return ResponseEntity.ok(userService.userExistsByPhoneNumber(phoneNumber))
    }

    @GetMapping("/exists/email")
    fun existsByEmail(
        @RequestParam email: String
    ): ResponseEntity<UserExistsResponse> {
        return ResponseEntity.ok(userService.userExistsByEmail(email))
    }

    @GetMapping("/me")
    fun getMe(): ResponseEntity<UserResponse> {
        val userId = currentUserService.getCurrentUserId()
        return ResponseEntity.ok(userService.getCurrentUser(userId))
    }

    @PatchMapping
    fun updateMe(
        @RequestBody request: UpdateCurrentUserRequest
    ): ResponseEntity<UserResponse> {
        val userId = currentUserService.getCurrentUserId()
        return ResponseEntity.ok(userService.updateCurrentUser(userId, request))
    }
}