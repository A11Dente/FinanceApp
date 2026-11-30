package com.example.financeapp.data

import com.example.financeapp.TransactionDao
import com.example.financeapp.TransactionEntity
import com.example.financeapp.TransactionType
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.financeapp.domain.TransactionType as DomainTransactionType

internal class RoomTransactionRepository(
    private val dao: TransactionDao,
) : TransactionRepository {

    override fun observeTransactions(): Flow<List<Transaction>> =
        dao.observeAll().map { entities -> entities.map { entity -> entity.toDomain() } }

    override suspend fun add(transaction: Transaction) {
        dao.insert(transaction.toEntity())
    }
}

private fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    amount = amount.toLong(),
    type = when (type) {
        TransactionType.INCOME -> DomainTransactionType.INCOME
        TransactionType.EXPENSE -> DomainTransactionType.EXPENSE
    },
    description = description,
)

private fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    amount = amount.toInt(),
    type = when (type) {
        DomainTransactionType.INCOME -> TransactionType.INCOME
        DomainTransactionType.EXPENSE -> TransactionType.EXPENSE
    },
    description = description,
)
