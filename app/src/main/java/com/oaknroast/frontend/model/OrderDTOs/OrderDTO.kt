import com.oaknroast.frontend.model.OrderDTOs.OrderItemDTO
import com.oaknroast.backend.order.enums.OrderStatus

data class OrderDTO(
    val id: Long?,
    val finalAmount: Double?,
    val orderStatus: OrderStatus?,
    val createdAt: String?,
    val pickupTime: String?,
    val items: List<OrderItemDTO> = emptyList(),
    val userId: Long
)