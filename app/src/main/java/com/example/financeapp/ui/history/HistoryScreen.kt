@file:Suppress("FunctionNaming")

package com.example.financeapp.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionType

@Composable
internal fun HistoryScreen(state: HistoryState, onIntent: (HistoryIntent) -> Unit, onOpenEditor: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (state) {
            HistoryState.Loading -> HistoryLoading()
            HistoryState.LoadFailed -> HistoryLoadFailed(onIntent)
            is HistoryState.Ready -> HistoryContent(state, onOpenEditor)
        }
    }
}

@Composable
private fun HistoryLoading() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun HistoryLoadFailed(onIntent: (HistoryIntent) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.history_load_failed),
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
            Button(onClick = { onIntent(HistoryIntent.Retry) }) {
                Text(text = stringResource(R.string.history_retry))
            }
        }
    }
}

@Composable
private fun HistoryContent(state: HistoryState.Ready, onOpenEditor: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.history_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        BalanceCard(balance = state.balance)
        Button(
            onClick = onOpenEditor,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.history_add_operation))
        }
        if (state.transactions.isEmpty()) {
            Text(text = stringResource(R.string.history_empty))
        } else {
            HistoryList(transactions = state.transactions)
        }
    }
}

@Composable
private fun BalanceCard(balance: Long) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.history_title),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = stringResource(R.string.history_balance, balance),
                style = MaterialTheme.typography.headlineMedium,
            )
        }
    }
}

@Composable
private fun HistoryList(transactions: List<Transaction>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(transactions, key = { it.id }) { transaction ->
            TransactionRow(transaction)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun TransactionRow(transaction: Transaction) {
    val rowRes = when (transaction.type) {
        TransactionType.INCOME -> R.string.history_income_row
        TransactionType.EXPENSE -> R.string.history_expense_row
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = transaction.description)
        Text(
            text = stringResource(rowRes, transaction.description, transaction.amount),
            color = when (transaction.type) {
                TransactionType.INCOME -> MaterialTheme.colorScheme.primary
                TransactionType.EXPENSE -> MaterialTheme.colorScheme.onSurface
            },
        )
    }
}
