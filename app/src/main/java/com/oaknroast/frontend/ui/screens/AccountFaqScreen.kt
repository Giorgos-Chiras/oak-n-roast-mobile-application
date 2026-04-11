package com.oaknroast.frontend.ui.screens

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
import com.oaknroast.frontend.ui.components.text.SubtitleText
import com.oaknroast.frontend.ui.components.text.TitleText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountFaqScreen(
    onBackClick: () -> Unit
) {
    val faqItems = remember {
        listOf(
            "How do I place an order?" to
                    "Browse the menu, add items to your cart, choose your pickup time, and complete checkout. Orders are prepared for pickup only.",

            "Is delivery available?" to
                    "No. All orders are pickup only and must be collected from the store at your selected time.",

            "How do payments work?" to
                    "Orders are not paid in the app. You will pay in-store when you pick up your order.",

            "How do saved orders work?" to
                    "Saved orders let you quickly reorder your favorite combinations without selecting each item again.",

            "Can I place another order while one is active?" to
                    "No. You can only have one active order at a time. Once your current order is completed or cancelled, you can place another one.",

            "How do I know when my order is ready?" to
                    "You will see the updated order status in the app, and you may also receive a notification when your order is ready for pickup.",

            "How do cashback and coupons work?" to
                    "Cashback and coupons must be applied when placing your order. They cannot be added after checkout or redeemed at pickup.",

            "Why can’t I use my cashback or coupon?" to
                    "Make sure you select it during checkout. Some coupons may have conditions, expiry dates, or usage limits.",

            "Can I edit my profile information?" to
                    "Yes. In Account Settings, tap the edit button on your profile card to update your details.",

            "What happens if I delete my account?" to
                    "Your account will be disabled first, and permanent deletion will be scheduled after 14 days. After permanent deletion the account is unrecoverable.",

            "Why can’t I reorder a saved order?" to
                    "Reordering may be unavailable if you already have an active order, or if one or more items in the saved order are no longer available.",

            "Can menu items become unavailable?" to
                    "Yes. Some items may be inactive, unavailable, or updated by staff, which may affect ordering or reordering."
        )
    }

    HandleBackPress(
        onBack = onBackClick
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        OakHeader(onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            TitleText(text = "FAQ")

            Spacer(modifier = Modifier.height(8.dp))

            SubtitleText(text = "Frequently asked questions")

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(faqItems) { (question, answer) ->
                    FaqItemCard(
                        question = question,
                        answer = answer
                    )
                }
            }
        }
    }
}