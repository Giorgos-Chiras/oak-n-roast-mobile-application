package com.oaknroast.backend.user.Service

import com.oaknroast.backend.services.CurrentUserService
import com.oaknroast.backend.user.DTO.*
import com.oaknroast.backend.user.enums.AccountStatus
import com.oaknroast.backend.user.enums.Role
import com.oaknroast.backend.user.exception.DuplicateEmailException
import com.oaknroast.backend.user.exception.DuplicatePhoneNumberException
import com.oaknroast.backend.user.exception.RoleNotFoundException
import com.oaknroast.backend.user.exception.UserNotFoundException
import com.oaknroast.backend.user.model.User
import com.oaknroast.backend.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class UserServiceImpl(
    private val userRepository: UserRepository,
    private val currentUserService: CurrentUserService
) : UserService {

    @Transactional
    override fun createUser(request: CreateUserRequest): UserResponse {
        val fullName = request.fullName.trim()
        val email = request.email.trim().lowercase()
        val phoneNumber = request.phoneNumber.trim()

        if (fullName.isBlank()) {
            throw IllegalArgumentException("Full name is required")
        }

        if (email.isBlank()) {
            throw IllegalArgumentException("Email is required")
        }

        if (phoneNumber.isBlank()) {
            throw IllegalArgumentException("Phone number is required")
        }

        if (userRepository.existsByEmail(email)) {
            throw DuplicateEmailException(email)
        }

        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw DuplicatePhoneNumberException(phoneNumber)
        }

        val savedUser = userRepository.save(
            User(
                fullName = fullName,
                email = email,
                phoneNumber = phoneNumber,
                role = request.role ?: Role.CUSTOMER
            )
        )

        return savedUser.toResponse()
    }

    @Transactional(readOnly = true)
    override fun getUserById(userId: Long): UserResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { UserNotFoundException(userId) }

        return user.toResponse()
    }

    @Transactional(readOnly = true)
    override fun getAllUsers(): List<UserResponse> {
        return userRepository.findAll()
            .map { it.toResponse() }
    }

    @Transactional
    override fun updateUser(userId: Long, request: UpdateUserRequest): UserResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { UserNotFoundException(userId) }

        request.fullName?.trim()?.let {
            if (it.isBlank()) throw IllegalArgumentException("Full name cannot be blank")
            user.fullName = it
        }

        request.email?.trim()?.lowercase()?.let { newEmail ->
            if (newEmail.isBlank()) throw IllegalArgumentException("Email cannot be blank")
            if (newEmail != user.email && userRepository.existsByEmail(newEmail)) {
                throw DuplicateEmailException(newEmail)
            }
            user.email = newEmail
        }

        request.role?.let {
            user.role = it
        }

        request.status?.let { newStatus ->
            user.status = newStatus
            user.disabledAt = if (newStatus == AccountStatus.DISABLED) {
                LocalDateTime.now()
            } else {
                null
            }
        }

        return user.toResponse()
    }

    @Transactional
    override fun disableUser(userId: Long): UserResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { UserNotFoundException(userId) }

        user.status = AccountStatus.DISABLED
        user.disabledAt = LocalDateTime.now()

        return user.toResponse()
    }

    private fun User.toResponse(): UserResponse {
        return UserResponse(
            id = this.id!!,
            fullName = this.fullName,
            email = this.email,
            phoneNumber = this.phoneNumber,
            role = this.role.name,
            status = this.status.name
        )
    }

    @Transactional(readOnly = true)
    override fun getUserByPhoneNumber(phoneNumber: String): UserResponse {
        val normalizedPhoneNumber = phoneNumber.trim()
        if (normalizedPhoneNumber.isBlank()) {
            throw IllegalArgumentException("Phone number is required")
        }

        val user = userRepository.findByPhoneNumber(normalizedPhoneNumber)
            .orElseThrow {
                IllegalArgumentException("No user found for phone number: $normalizedPhoneNumber")
            }

        return user.toResponse()
    }

    @Transactional(readOnly = true)
    override fun userExistsByPhoneNumber(phoneNumber: String): UserExistsResponse {
        val normalizedPhoneNumber = phoneNumber.trim()
        if (normalizedPhoneNumber.isBlank()) {
            throw IllegalArgumentException("Phone number is required")
        }

        return UserExistsResponse(
            exists = userRepository.existsByPhoneNumber(normalizedPhoneNumber)
        )
    }

    @Transactional(readOnly = true)
    override fun userExistsByEmail(email: String): UserExistsResponse {
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail.isBlank()) {
            throw IllegalArgumentException("Email is required")
        }

        return UserExistsResponse(
            exists = userRepository.existsByEmail(normalizedEmail)
        )
    }

    @Transactional(readOnly = true)
    override fun getCurrentUser(userId: Long): UserResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { UserNotFoundException(userId) }

        return user.toResponse()
    }

    @Transactional
    override fun updateCurrentUser(userId: Long, request: UpdateCurrentUserRequest): UserResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { UserNotFoundException(userId) }

        currentUserService.verifyCustomerOwnershipOrThrow(userId)

        request.fullName?.trim()?.let {
            if (it.isBlank()) throw IllegalArgumentException("Full name cannot be blank")
            user.fullName = it
        }

        request.email?.trim()?.lowercase()?.let { newEmail ->
            if (newEmail.isBlank()) throw IllegalArgumentException("Email cannot be blank")
            if (newEmail != user.email && userRepository.existsByEmail(newEmail)) {
                throw DuplicateEmailException(newEmail)
            }
            user.email = newEmail
        }

        return user.toResponse()
    }

    override fun updateRole(userId: Long, role: String): UserResponse {
        val user = userRepository.findById(userId).orElseThrow { UserNotFoundException(userId) }
        var roleEnum: Role? = null
        try {
            roleEnum = Role.valueOf(role.uppercase())
        } catch (exception: IllegalArgumentException) {
            throw RoleNotFoundException()
        }


        user.role = roleEnum

        val saved = userRepository.save(user)
        return saved.toResponse()

    }
}