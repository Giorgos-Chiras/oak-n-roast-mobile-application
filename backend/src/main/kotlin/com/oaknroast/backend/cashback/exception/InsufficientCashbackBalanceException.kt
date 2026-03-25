package com.oaknroast.backend.cashback.exception

import java.math.BigDecimal

class InsufficientCashbackBalanceException(
    balance: BigDecimal,
    requested: BigDecimal
) : CashbackException(
    "Insufficient cashback balance. Available: $balance, Requested: $requested"
)