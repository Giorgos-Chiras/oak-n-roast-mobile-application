
import com.oaknroast.backend.order.DTO.OrderItemDTO
import java.math.BigDecimal
import java.time.LocalDateTime

class OrderDTO(
    val id: Long?,
    val finalAmount: BigDecimal?,
    val orderStatus: String?,
    val createdAt: LocalDateTime?,
    val pickupTime: LocalDateTime?,
    val items: List<OrderItemDTO> = emptyList(),
    val userId: Long,
    val userName: String,
    val phoneNumber: String?,
    val isSaved: Boolean = false
)