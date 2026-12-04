package com.example.financeapp.data

import android.database.sqlite.SQLiteException
import com.example.financeapp.TransactionDatabase
import com.example.financeapp.TransactionEntity
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomTransactionRepository(
    database: TransactionDatabase,
) : TransactionRepository {
    private val dao = database.transactionDao()

    override fun observeTransactions(): Flow<List<Transaction>> = dao.observeAll().map { entities ->
        entities.map { entity ->
            Transaction(
                id = entity.id,
                amount = entity.amount,
                type = entity.type,
                description = entity.description,
            )
        }
    }

    override suspend fun add(transaction: Transaction) {
        try {
            dao.insert(
                TransactionEntity(
                    id = transaction.id,
                    amount = transaction.amount,
                    type = transaction.type,
                    description = transaction.description,
                ),
            )
        } catch (error: SQLiteException) {
            throw IllegalStateException("Could not save transaction", error)
        }
    }
}
