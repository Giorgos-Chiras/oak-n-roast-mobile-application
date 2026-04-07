package com.oaknroast.backend.user.Service

import com.oaknroast.backend.user.DTO.*

interface UserService {
    fun createUser(request: CreateUserRequest): UserResponse
    fun getUserById(userId: Long): UserResponse
    fun getAllUsers(): List<UserResponse>
    fun updateUser(userId: Long, request: UpdateUserRequest): UserResponse
    fun disableUser(userId: Long): UserResponse
    fun getUserByPhoneNumber(phoneNumber: String): UserResponse
    fun userExistsByPhoneNumber(phoneNumber: String): UserExistsResponse
    fun userExistsByEmail(email: String): UserExistsResponse
    fun getCurrentUser(userId: Long): UserResponse
    fun updateCurrentUser(userId: Long, request: UpdateCurrentUserRequest): UserResponse
    fun updateRole(userId: Long, role: String): UserResponse
}