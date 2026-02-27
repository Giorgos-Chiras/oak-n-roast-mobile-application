import com.oaknroast.backend.order.DTO.OrderItemDTO
import com.oaknroast.backend.order.enums.OrderStatus
import java.math.BigDecimal
import java.time.LocalDateTime

class OrderDTO(
    val id: Long?,
    val totalAmount: BigDecimal?,
    val finalAmount: BigDecimal?,
    val orderStatus: OrderStatus?,
    val createdAt: LocalDateTime?,
    val pickupTime: LocalDateTime?,
    val items: List<OrderItemDTO> = emptyList()
)