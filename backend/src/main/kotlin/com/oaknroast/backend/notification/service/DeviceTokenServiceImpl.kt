package com.oaknroast.backend.notification.service


import com.oaknroast.backend.user.exception.UserNotFoundException
import com.oaknroast.backend.notification.models.DeviceToken
import com.oaknroast.backend.notification.repository.DeviceTokenRepository
import com.oaknroast.backend.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional


@Service
class DeviceTokenServiceImpl(
    private val deviceTokenRepository: DeviceTokenRepository,
    private val userRepository: UserRepository
) : DeviceTokenService {

    @Transactional
    override fun registerToken(userId: Long, token: String) {
        val trimmedToken = token.trim()
        if (trimmedToken.isBlank()) {
            throw IllegalArgumentException("Device token is required")
        }

        val user = userRepository.findById(userId)
            .orElseThrow { UserNotFoundException("User not found") }

        val existingToken = deviceTokenRepository.findByToken(trimmedToken)

        when {
            existingToken == null -> {
                deviceTokenRepository.save(
                    DeviceToken(
                        user = user,
                        token = trimmedToken
                    )
                )
            }

            existingToken.user.id == userId -> {
                return
            }

            else -> {
                existingToken.user = user
            }
        }
    }

    @Transactional
    override fun unregisterToken(token: String) {
        val trimmedToken = token.trim()
        if (trimmedToken.isBlank()) {
            throw IllegalArgumentException("Device token is required")
        }

        deviceTokenRepository.deleteByToken(trimmedToken)
    }
}