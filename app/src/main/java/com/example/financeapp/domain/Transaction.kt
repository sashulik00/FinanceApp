package com.example.financeapp.domain

internal enum class TransactionType {
    INCOME,
    EXPENSE,
}

internal data class Transaction(
    val id: Long = 0L,
    val amount: Int,
    val type: TransactionType,
    val description: String,
) {
    val signedAmount: Long
        get() = when (type) {
            TransactionType.INCOME -> amount.toLong()
            TransactionType.EXPENSE -> -amount.toLong()
        }
}
