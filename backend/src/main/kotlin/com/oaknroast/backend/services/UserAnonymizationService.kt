package com.oaknroast.backend.services

import com.oaknroast.backend.user.enums.AccountStatus
import com.oaknroast.backend.user.model.User
import com.oaknroast.backend.user.repository.UserRepository
import jakarta.transaction.Transactional
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class UserAnonymizationService(
    private val userRepository: UserRepository
) {

    @Scheduled(cron = "0 0 3 * * *", zone = "Europe/Nicosia")
    @Transactional
    fun anonymizeDisabledUsers() {
        val cutoff = LocalDateTime.now().minusDays(14)

        val users = userRepository.findAllByStatusAndDisabledAtBefore(
            AccountStatus.DISABLED,
            cutoff
        )

        users.forEach { user ->
            anonymize(user)
        }
    }

    private fun anonymize(user: User) {
        val safeId = user.id ?: throw IllegalStateException("User id cannot be null")

        user.fullName = "Deleted User"
        user.email = "deleted_$safeId@deleted.oaknroast.local"
        user.phoneNumber = "deleted_$safeId"
        user.status = AccountStatus.DELETED

        user.disabledAt = null
    }
}