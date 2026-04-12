package com.oaknroast.frontend.ui.screens.account

import OakHeader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oaknroast.frontend.BackHandler.HandleBackPress
import com.oaknroast.frontend.ui.components.AccountSettings.FaqItemCard
import com.oaknroast.frontend.ui.components.text.TitleText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountFaqScreen(
    onBackClick: () -> Unit
) {
    data class FaqItem(val question: String, val answer: String)
    data class FaqCategory(val title: String, val items: List<FaqItem>)

    val faqCategories = remember {
        listOf(
            FaqCategory(
                title = "Orders",
                items = listOf(
                    FaqItem(
                        "How do I place an order?",
                        "Browse the menu, add items to your cart, select your preferred pickup time, and proceed to checkout. All orders are pickup only — we do not offer delivery for the time being."
                    ),
                    FaqItem(
                        "Can I have more than one active order at a time?",
                        "No. Only one active order is allowed at a time. You can place a new order once your current one is either completed or cancelled."
                    ),
                    FaqItem(
                        "How do I pay for my order?",
                        "Payment is made in-store at the time of pickup. The app does not currently process payments directly."
                    ),
                    FaqItem(
                        "How will I know when my order is ready?",
                        "Your order status will update in real time within the app. You may also receive a push notification when your order is ready for collection."
                    ),
                    FaqItem(
                        "Can I cancel or edit my order after placing it?",
                        "Order editing is not supported after checkout. If you need to cancel, check your active order screen for cancellation options while the order is still being processed."
                    ),
                    FaqItem(
                        "What are saved orders?",
                        "Saved orders let you store your favorite item combinations for quick reordering. Instead of rebuilding your cart each time, you can load a saved order and go straight to checkout."
                    ),
                    FaqItem(
                        "Why can't I reorder a saved order?",
                        "Reordering may be blocked if you already have an active order, or if one or more items in the saved order have since become unavailable or been removed from the menu."
                    ),
                    FaqItem(
                        "Can menu items become unavailable?",
                        "Yes. Items can be marked inactive or temporarily unavailable by staff at any time. If an item in your saved order is affected, reordering may not be possible until it becomes available again."
                    )
                )
            ),
            FaqCategory(
                title = "Cashback",
                items = listOf(
                    FaqItem(
                        "How do I earn cashback?",
                        "Cashback can be earned at checkout in-store only. Show your cashback qr code your cashier or your phone number and ask to redeem cashback."
                    ),
                    FaqItem(
                        "How do I redeem my cashback?",
                        "Cashback can be redeemed at checkout in-store only. Ask your cashier to redeem your cashback balance before payment."
                    ),
                    FaqItem(
                        "Does cashback expire?",
                        "No, any cashback earned can be used indefinitely"
                    ),
                    FaqItem(
                        "Can cashback be transferred?",
                        "No, any cashback earned cannot be transfered."
                    )
                )
            ),
            FaqCategory(
                title = "Coupons",
                items = listOf(
                    FaqItem(
                        "How do I apply a coupon?",
                        "Coupons can be used at checkout in-store only. Ask your cashier to redeem your coupon before payment."
                    ),

                    FaqItem(
                        "Why isn't my coupon working?",
                        "Your coupon may be expired, have already reached its usage limit. Review the coupon's terms for any conditions or restrictions."
                    ),
                    FaqItem(
                        "Can I use multiple coupons on one order?",
                        "Generally only one coupon can be applied per order."
                    )
                )
            ),
            FaqCategory(
                title = "Account",
                items = listOf(
                    FaqItem(
                        "How do I update my profile information?",
                        "Go to Account Settings and tap the edit button on your profile card. You can update your name, contact details, and other personal information from there."
                    ),
                    FaqItem(
                        "What happens when I delete my account?",
                        "Your account is first disabled immediately. Permanent deletion is then scheduled after a 14-day grace period. Once permanently deleted, your account and all associated data cannot be recovered."
                    ),
                    FaqItem(
                        "Can I recover my account after deletion?",
                        "If your account has been disabled but permanent deletion has not yet occurred, contact support within the 14-day window. After permanent deletion, recovery is not possible."
                    ),
                    FaqItem(
                        "Is my personal data safe?",
                        "Yes. Your data is stored securely and is only used to operate your account and improve your experience."
                    )
                )
            )
        )
    }

    HandleBackPress(onBack = onBackClick)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OakHeader(onBackClick = onBackClick)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
        ) {

            faqCategories.forEach { category ->
                item {
                    TitleText(text = category.title)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                items(category.items) { faqItem ->
                    FaqItemCard(
                        question = faqItem.question,
                        answer = faqItem.answer
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}