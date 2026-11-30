package com.example.financeapp.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionType

@Composable
@Suppress("FunctionNaming")
fun HistoryScreen(state: HistoryState, onIntent: (HistoryIntent) -> Unit, onAddClick: () -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        when (state) {
            HistoryState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            HistoryState.LoadFailed -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Не удалось загрузить операции",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { onIntent(HistoryIntent.Retry) }) {
                        Text(text = "Повторить")
                    }
                }
            }

            is HistoryState.Ready -> {
                ReadyHistoryContent(
                    state = state,
                    onAddClick = onAddClick,
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun ReadyHistoryContent(state: HistoryState.Ready, onAddClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = "Баланс: ${state.balance} ₽",
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onAddClick,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "Добавить операцию")
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (state.transactions.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Операций пока нет",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(
                    items = state.transactions,
                    key = { transaction -> transaction.id },
                ) { transaction ->
                    TransactionRow(transaction = transaction)
                }
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TransactionRow(transaction: Transaction) {
    val formattedAmount = when (transaction.type) {
        TransactionType.INCOME -> "+${transaction.amount} ₽"
        TransactionType.EXPENSE -> "-${transaction.amount} ₽"
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = transaction.description,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = formattedAmount,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
