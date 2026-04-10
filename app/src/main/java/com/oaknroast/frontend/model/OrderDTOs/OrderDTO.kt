import com.oaknroast.frontend.model.OrderDTOs.OrderItemDTO

data class OrderDTO(
    val id: Long?,
    val finalAmount: Double?,
    val orderStatus: String?,
    val createdAt: String?,
    val pickupTime: String?,
    val items: List<OrderItemDTO> = emptyList(),
    val userId: Long,
    val userName: String? = null,
    val phoneNumber: String? = null,
    val isSaved: Boolean = false
)