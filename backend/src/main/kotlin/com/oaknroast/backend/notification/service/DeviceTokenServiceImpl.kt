package com.oaknroast.backend.notification.service


import com.oaknroast.backend.UserAndAuth.user.exception.UserNotFoundException
import com.oaknroast.backend.notification.models.DeviceToken
import com.oaknroast.backend.notification.repository.DeviceTokenRepository
import com.oaknroast.backend.UserAndAuth.user.Repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional


@Service
class DeviceTokenServiceImpl(
    private val deviceTokenRepository: DeviceTokenRepository,
    private val userRepository: UserRepository
) : DeviceTokenService {

    @Transactional
    override fun registerToken(userId: Long, token: String) {
        val user = userRepository.findById(userId)
            .orElseThrow { UserNotFoundException(userId) }

        val existingToken = deviceTokenRepository.findByUserId(userId)
        when {
            existingToken == null -> {
                deviceTokenRepository.save(DeviceToken(user = user, token = token))
            }
            existingToken.token == token -> {
                return
            }
            else -> {
                deviceTokenRepository.delete(existingToken)
                deviceTokenRepository.save(DeviceToken(user = user, token = token))
            }
        }
    }

    @Transactional
    override fun unregisterToken(token: String) {
        deviceTokenRepository.deleteByToken(token)
    }
}