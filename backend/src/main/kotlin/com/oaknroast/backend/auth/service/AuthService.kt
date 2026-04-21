package com.oaknroast.backend.user.auth.service

import com.google.firebase.auth.FirebaseAuth
import com.oaknroast.backend.auth.DTO.*
import com.oaknroast.backend.cashback.model.CashbackAccount
import com.oaknroast.backend.cashback.repository.CashbackAccountRepository
import com.oaknroast.backend.services.FirebaseAuthService
import com.oaknroast.backend.services.JwtService
import com.oaknroast.backend.user.enums.AccountStatus
import com.oaknroast.backend.user.enums.Role
import com.oaknroast.backend.user.exception.DuplicateEmailException
import com.oaknroast.backend.user.exception.DuplicatePhoneNumberException
import com.oaknroast.backend.user.exception.UserNotFoundException
import com.oaknroast.backend.user.model.User
import com.oaknroast.backend.user.repository.UserRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.math.BigDecimal

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val firebaseAuthService: FirebaseAuthService,
    private val jwtService: JwtService,
    private val cashbackAccountRepository: CashbackAccountRepository,
) {

    @Transactional
    fun register(request: RegisterRequest): AuthResponse {

        //Get firebase token from frontend
        val decodedToken = firebaseAuthService.verifyIdToken(request.firebaseIdToken)

        //Validate token

        val firebaseUser = FirebaseAuth.getInstance().getUser(decodedToken.uid)

        //Ensure phone number is there
        val phoneNumber = firebaseUser.phoneNumber
            ?: throw ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Phone number missing from Firebase user record"
            )

        //Trim name and email
        val fullName = request.fullName.trim()
        val email = request.email.trim().lowercase()

        //Validate data
        if (fullName.isBlank()) throw IllegalArgumentException("Full name is required")
        if (email.isBlank()) throw IllegalArgumentException("Email is required")


        //Check for duplicate email and phone number

        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw DuplicatePhoneNumberException(phoneNumber)
        }

        if (userRepository.existsByEmail(email)) {
            throw DuplicateEmailException(email)
        }

        //Add user to repository
        val user = userRepository.save(
            User(
                fullName = fullName,
                email = email,
                phoneNumber = phoneNumber,
                role = Role.CUSTOMER
            )
        )

        //Create the cashback account
        cashbackAccountRepository.save(
            CashbackAccount(
                user = user,
                balance = BigDecimal.ZERO
            )
        )

        //Return the response with the token and dto
        return AuthResponse(
            token = jwtService.generateToken(user),
            user = user.toAuthUserDto()
        )
    }

    @Transactional(readOnly = true)
    fun login(request: LoginRequest): AuthResponse {
        //Get the firebase token
        val decodedToken = firebaseAuthService.verifyIdToken(request.firebaseIdToken)

        //Get the firebase user
        val firebaseUser = FirebaseAuth.getInstance().getUser(decodedToken.uid)

        //Validate phone number
        val phoneNumber = firebaseUser.phoneNumber
            ?: throw UserNotFoundException(
                "User with this phone number does not exist"
            )

        val user = userRepository.findByPhoneNumber(phoneNumber)
            .orElseThrow {
                ResponseStatusException(HttpStatus.NOT_FOUND, "No account found for this phone number")
            }

        //Ensure user accoutn is valid
        if (user.status == AccountStatus.DISABLED ) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "This account is disabled")
        }

        if (user.status == AccountStatus.DELETED ) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "This account is deleted")
        }

        //Return token
        return AuthResponse(
            token = jwtService.generateToken(user),
            user = user.toAuthUserDto()
        )
    }

    private fun User.toAuthUserDto(): AuthUserDto {
        return AuthUserDto(
            id = this.id!!,
            fullName = this.fullName,
            email = this.email,
            phoneNumber = this.phoneNumber,
            role = this.role.name,
            status = this.status.name
        )
    }

    //Check if a suer can login
     fun checkLogin(request: CheckLoginRequest) {
        val user = userRepository.findByPhoneNumber(request.phoneNumber)
            .orElseThrow {
                UserNotFoundException("User with this phone number does not exist")
            }

         if (user.status == AccountStatus.DISABLED) {
             throw UserNotFoundException("User account is disabled")
         }

         if (user.status == AccountStatus.DELETED) {
             throw UserNotFoundException("User account is deleted")
         }
    }

    //Checks if a user can be registered
     fun checkRegister(request: CheckRegisterRequest) {
        val email = request.email.trim().lowercase()
        val phoneNumber = request.phoneNumber.trim()

        if (email.isBlank()) {
            throw IllegalArgumentException("Email is required")
        }

        if (phoneNumber.isBlank()) {
            throw IllegalArgumentException("Phone number is required")
        }

        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw DuplicatePhoneNumberException("Phone number already registered")
        }

        if (userRepository.existsByEmail(email)) {
            throw DuplicateEmailException("Email already registered")
        }
    }
}
