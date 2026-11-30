package com.example.financeapp.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface HistoryState {
    data object Loading : HistoryState

    data class Ready(
        val transactions: List<Transaction> = emptyList(),
        val balance: Long = 0L,
    ) : HistoryState

    data object LoadFailed : HistoryState
}

sealed interface HistoryIntent {
    data object Retry : HistoryIntent
}

class HistoryViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {

    private val mutableState = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state: StateFlow<HistoryState> = mutableState.asStateFlow()

    private var observeJob: Job? = null

    init {
        startObserving()
    }

    fun onIntent(intent: HistoryIntent) {
        when (intent) {
            HistoryIntent.Retry -> {
                mutableState.value = HistoryState.Loading
                startObserving()
            }
        }
    }

    private fun startObserving() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            repository.observeTransactions()
                .catch {
                    mutableState.value = HistoryState.LoadFailed
                }
                .collect { transactions ->
                    val balance = transactions.sumOf(Transaction::signedAmount)
                    mutableState.value = HistoryState.Ready(transactions, balance)
                }
        }
    }

    companion object {
        fun factory(repository: TransactionRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = HistoryViewModel(repository) as T
        }
    }
}
