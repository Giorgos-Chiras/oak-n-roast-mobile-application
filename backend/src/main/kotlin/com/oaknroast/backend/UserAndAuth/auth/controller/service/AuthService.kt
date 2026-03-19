package com.oaknroast.backend.UserAndAuth.auth.service

import com.oaknroast.backend.UserAndAuth.auth.DTO.AuthResponse
import com.oaknroast.backend.UserAndAuth.auth.DTO.LoginRequest
import com.oaknroast.backend.UserAndAuth.auth.DTO.RegisterRequest
import com.oaknroast.backend.UserAndAuth.user.Repository.UserRepository
import com.oaknroast.backend.UserAndAuth.user.model.User
import org.springframework.stereotype.Service

@Service
class AuthService(
    private val userRepository: UserRepository
) {

    fun register(request: RegisterRequest): AuthResponse {
        if (userRepository.existsByPhoneNumber(request.phoneNumber)) {
            return AuthResponse(
                registrationStatus = "Error",
                message = "Phone number already registered"
            )
        }

        if (userRepository.existsByUsername(request.username)) {
            return AuthResponse(
                registrationStatus = "Error",
                message = "Username already registered"
            )
        }

        if (userRepository.existsByEmail(request.email)) {
            return AuthResponse(
                registrationStatus = "Error",
                message = "Email already registered"
            )
        }

        val user = User(
            username = request.username,
            email = request.email,
            phoneNumber = request.phoneNumber
        )

        userRepository.save(user)

        return AuthResponse(
            registrationStatus = "ProceedOTP",
            message = "User registered successfully"
        )
    }

    fun login(request: LoginRequest): AuthResponse {
        val user = userRepository.findByPhoneNumber(request.phoneNumber)

        return if (user.isPresent) {
            AuthResponse(
                registrationStatus = "ProceedOTP",
                message = "User found"
            )
        } else {
            AuthResponse(
                registrationStatus = "Error",
                message = "User not found"
            )
        }
    }
}