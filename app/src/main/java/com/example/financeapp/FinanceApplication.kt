package com.example.financeapp

import android.app.Application
import com.example.financeapp.data.RoomTransactionRepository
import com.example.financeapp.domain.TransactionRepository

internal class FinanceApplication : Application() {
    val transactions: TransactionRepository by lazy {
        RoomTransactionRepository(TransactionDatabase.open(this))
    }
}
