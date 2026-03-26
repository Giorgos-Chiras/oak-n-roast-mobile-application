package com.oaknroast.backend.cashback.exception

class CashbackAccountNotFoundException(
    userId: Long
) : CashbackException("Cashback account not found for user ID: $userId")