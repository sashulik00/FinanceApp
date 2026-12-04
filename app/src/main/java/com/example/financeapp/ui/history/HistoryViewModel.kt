package com.example.financeapp.ui.history

import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val HISTORY_LOG_TAG = "HistoryViewModel"

internal sealed interface HistoryState {
    object Loading : HistoryState

    data class Ready(
        val transactions: List<Transaction>,
        val balance: Long,
    ) : HistoryState

    object LoadFailed : HistoryState
}

internal sealed interface HistoryIntent {
    object Retry : HistoryIntent
}

internal class HistoryViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state: StateFlow<HistoryState> = mutableState.asStateFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onIntent(intent: HistoryIntent) {
        when (intent) {
            HistoryIntent.Retry -> observe()
        }
    }

    private fun observe() {
        observeJob?.cancel()
        mutableState.value = HistoryState.Loading
        observeJob = viewModelScope.launch {
            try {
                repository.observeTransactions().collect { transactions ->
                    val balance = transactions.sumOf(Transaction::signedAmount)
                    mutableState.value = HistoryState.Ready(transactions, balance)
                }
            } catch (error: SQLiteException) {
                Log.e(HISTORY_LOG_TAG, "Could not observe transactions", error)
                mutableState.value = HistoryState.LoadFailed
            } catch (error: IllegalStateException) {
                Log.e(HISTORY_LOG_TAG, "Could not observe transactions", error)
                mutableState.value = HistoryState.LoadFailed
            }
        }
    }
}
