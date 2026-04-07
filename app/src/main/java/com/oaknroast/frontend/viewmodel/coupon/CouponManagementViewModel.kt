package com.oaknroast.frontend.viewmodel.coupon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponCreateDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponDTO
import com.oaknroast.frontend.model.CouponDTOs.DTO.CouponUpdateDTO
import com.oaknroast.frontend.repository.CouponRepository
import com.oaknroast.frontend.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CouponsManagementViewModel(
    private val couponRepository: CouponRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CouponsManagementUiState())
    val uiState: StateFlow<CouponsManagementUiState> = _uiState.asStateFlow()

    private val _availableUsers = MutableStateFlow<List<Pair<Long, String>>>(emptyList())
    val availableUsers: StateFlow<List<Pair<Long, String>>> = _availableUsers.asStateFlow()

    init {
        loadCoupons()
        loadUsers()
    }

    fun loadCoupons() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            couponRepository.getAllCoupons()
                .onSuccess { coupons ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        items = coupons
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Failed to load coupons"
                    )
                }
        }
    }

    fun loadUsers() {
        viewModelScope.launch {
            userRepository.getAllUsers()
                .onSuccess { users ->
                    _availableUsers.value = users
                        .filter { user ->
                            user.role == "CUSTOMER"
                        }
                        .map { user ->
                            user.id to "${user.fullName} • ${user.phoneNumber}"
                        }
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Failed to load users"
                    )
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    fun createCoupon(
        name: String,
        description: String,
        type: String,
        redemptionDescription: String,
        valid: Boolean,
        expiryDate: String
    ) {
        if (name.isBlank() || type.isBlank() || redemptionDescription.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please fill all required fields"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            val dto = CouponCreateDTO(
                name = name.trim(),
                description = description.trim().ifBlank { null },
                type = type,
                redemptionDescription = redemptionDescription.trim(),
                valid = valid,
                expiryDate = expiryDate.trim().ifBlank { null }
            )

            couponRepository.createCoupon(dto)
                .onSuccess { created ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        items = listOf(created) + _uiState.value.items,
                        successMessage = "Coupon created successfully"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to create coupon"
                    )
                }
        }
    }

    fun updateCoupon(
        original: CouponDTO,
        name: String,
        description: String,
        type: String,
        redemptionDescription: String,
        expiryDate: String
    ) {
        val dto = CouponUpdateDTO(
            name = name.trim().ifBlank { original.name },
            description = description.trim().ifBlank { original.description ?: "" },
            type = type.ifBlank { original.type },
            redemptionDescription = redemptionDescription.trim().ifBlank { original.redemptionDescription },
            expiryDate = expiryDate.trim().ifBlank { original.expiryDate }
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            couponRepository.updateCoupon(original.id, dto)
                .onSuccess { updated ->
                    val updatedItems = _uiState.value.items.map { item ->
                        if (item.id == updated.id) updated else item
                    }

                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        items = updatedItems,
                        successMessage = "Coupon updated successfully"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to update coupon"
                    )
                }
        }
    }

    fun toggleValidity(id: Long) {
        val currentItems = _uiState.value.items
        val targetItem = currentItems.find { it.id == id } ?: return
        val newValidity = !targetItem.valid

        val optimisticItems = currentItems.map { item ->
            if (item.id == id) {
                CouponDTO(
                    id = item.id,
                    name = item.name,
                    description = item.description,
                    type = item.type,
                    redemptionDescription = item.redemptionDescription,
                    valid = newValidity,
                    expiryDate = item.expiryDate
                )
            } else item
        }

        _uiState.value = _uiState.value.copy(
            items = optimisticItems,
            errorMessage = null
        )

        viewModelScope.launch {
            couponRepository.toggleCouponValidity(id)
                .onFailure { error ->
                    val revertedItems = _uiState.value.items.map { item ->
                        if (item.id == id) {
                            CouponDTO(
                                id = item.id,
                                name = item.name,
                                description = item.description,
                                type = item.type,
                                redemptionDescription = item.redemptionDescription,
                                valid = targetItem.valid,
                                expiryDate = item.expiryDate
                            )
                        } else item
                    }

                    _uiState.value = _uiState.value.copy(
                        items = revertedItems,
                        errorMessage = error.message ?: "Failed to update validity"
                    )
                }
        }
    }

    fun deleteCoupon(id: Long) {
        val currentItems = _uiState.value.items
        val updatedItems = currentItems.filterNot { it.id == id }

        _uiState.value = _uiState.value.copy(
            items = updatedItems,
            errorMessage = null,
            successMessage = null
        )

        viewModelScope.launch {
            couponRepository.deleteCoupon(id)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Coupon deleted successfully"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        items = currentItems,
                        errorMessage = error.message ?: "Failed to delete coupon"
                    )
                }
        }
    }

    fun assignCouponToUser(userId: Long, couponId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            val alreadyHasCoupon = couponRepository.getUserCoupons(userId, redeemed = null)
                .getOrNull()
                ?.any { it.couponId == couponId } == true

            if (alreadyHasCoupon) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    successMessage = "User already has this coupon and was skipped"
                )
                return@launch
            }

            couponRepository.assignCouponToUser(userId, couponId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        successMessage = "Coupon assigned successfully"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = error.message ?: "Failed to assign coupon"
                    )
                }
        }
    }

    fun normalizePhoneNumber(input: String): String {
        val trimmed = input.trim()
        return if (trimmed.startsWith("+")) trimmed else "+357$trimmed"
    }

    fun assignCouponByPhone(phoneInput: String, couponId: Long) {
        val phone = normalizePhoneNumber(phoneInput)

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            userRepository.getUserByPhoneNumber(phone)
                .onSuccess { user ->
                    val alreadyHasCoupon = couponRepository.getUserCoupons(user.id, redeemed = null)
                        .getOrNull()
                        ?.any { it.couponId == couponId } == true

                    if (alreadyHasCoupon) {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            successMessage = "User already has this coupon and was skipped"
                        )
                        return@onSuccess
                    }

                    couponRepository.assignCouponToUser(user.id, couponId)
                        .onSuccess {
                            _uiState.value = _uiState.value.copy(
                                isSaving = false,
                                successMessage = "Coupon assigned successfully"
                            )
                        }
                        .onFailure { error ->
                            _uiState.value = _uiState.value.copy(
                                isSaving = false,
                                errorMessage = error.message ?: "Failed to assign coupon"
                            )
                        }
                }
                .onFailure {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = "User with this phone number was not found"
                    )
                }
        }
    }

    fun assignCouponToManyUsersSkippingExisting(
        userIds: List<Long>,
        couponId: Long
    ) {
        if (userIds.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "No users selected"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            var assignedCount = 0

            for (userId in userIds) {
                val alreadyHasCoupon = couponRepository.getUserCoupons(userId, redeemed = null)
                    .getOrNull()
                    ?.any { it.couponId == couponId } == true

                if (alreadyHasCoupon) continue

                couponRepository.assignCouponToUser(userId, couponId)
                    .onSuccess {
                        assignedCount++
                    }
                    .onFailure {
                    }
            }

            _uiState.value = _uiState.value.copy(
                isSaving = false,
                successMessage = "Coupon assigned to $assignedCount customer(s)"
            )
        }
    }

    fun assignCouponToAllCustomersSkippingExisting(couponId: Long) {
        val customerIds = availableUsers.value.map { it.first }
        assignCouponToManyUsersSkippingExisting(customerIds, couponId)
    }
}

