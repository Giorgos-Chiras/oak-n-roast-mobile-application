package com.oaknroast.frontend.ui.screens.account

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
                        "Browse the menu, add items to your cart, choose a pickup time, and place your order. All orders are pickup only — we do not offer delivery."
                    ),
                    FaqItem(
                        "How do I pay for my order?",
                        "All payments are made in-store at pickup. The app is used for placing orders only and does not process payments."
                    ),
                    FaqItem(
                        "Can I have more than one active order at a time?",
                        "No. Only one active order is allowed at a time. You can place a new order once your current one is completed or cancelled."
                    ),
                    FaqItem(
                        "How will I know when my order is ready?",
                        "Your order status updates in real time in the app. You may also receive a notification when your order is ready for pickup."
                    ),
                    FaqItem(
                        "Can I cancel or edit my order after placing it?",
                        "Orders cannot be edited after checkout. You may cancel your order from the active order screen while it is still being processed."
                    ),
                    FaqItem(
                        "What are saved orders?",
                        "Saved orders let you store your favorite combinations for quick reordering without rebuilding your cart each time."
                    ),
                    FaqItem(
                        "Why can't I reorder a saved order?",
                        "Reordering may not be available if you already have an active order, or if some items in the saved order are no longer available."
                    ),
                    FaqItem(
                        "Can menu items become unavailable?",
                        "Yes. Items can be marked unavailable at any time. If an item in your saved order is unavailable, you may not be able to reorder it."
                    )
                )
            ),

            FaqCategory(
                title = "Cashback",
                items = listOf(
                    FaqItem(
                        "How do I earn cashback?",
                        "Cashback is earned in-store at checkout. Show your cashback QR code or provide your phone number to the cashier."
                    ),
                    FaqItem(
                        "How do I redeem my cashback?",
                        "Cashback is redeemed in-store during payment. Ask the cashier to apply your cashback before completing your purchase."
                    ),
                    FaqItem(
                        "Can I use cashback in the app?",
                        "No. Cashback cannot be applied in the app and is only used in-store at checkout."
                    ),
                    FaqItem(
                        "Does cashback expire?",
                        "No, cashback does not expire and can be used anytime."
                    ),
                    FaqItem(
                        "Can cashback be transferred?",
                        "No, cashback is tied to your account and cannot be transferred."
                    )
                )
            ),

            FaqCategory(
                title = "Coupons",
                items = listOf(
                    FaqItem(
                        "How do I use a coupon?",
                        "Coupons are redeemed in-store at checkout. Show your coupon QR code to the cashier before payment."
                    ),
                    FaqItem(
                        "Can I apply coupons in the app?",
                        "No. Coupons cannot be applied within the app and are only used in-store."
                    ),
                    FaqItem(
                        "Why isn't my coupon working?",
                        "Your coupon may be expired, already used, or no longer valid. Please check the coupon details for any restrictions."
                    ),
                    FaqItem(
                        "Can I use multiple coupons on one order?",
                        "Usually only one coupon can be used per transaction."
                    )
                )
            ),

            FaqCategory(
                title = "Account",
                items = listOf(
                    FaqItem(
                        "How do I update my profile information?",
                        "Go to Account Settings and tap edit on your profile. You can update your name and contact details there."
                    ),
                    FaqItem(
                        "What happens when I delete my account?",
                        "Your account is disabled immediately. Permanent deletion happens after 14 days, after which your data cannot be recovered."
                    ),
                    FaqItem(
                        "Can I recover my account after deletion?",
                        "If deletion is still within the 14-day grace period, contact support. After that, recovery is not possible."
                    ),
                    FaqItem(
                        "Is my personal data safe?",
                        "Yes. Your data is securely stored and used only to support your account and improve your experience."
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