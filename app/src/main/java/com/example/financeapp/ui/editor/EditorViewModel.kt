package com.example.financeapp.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class EditorField {
    AMOUNT,
    DESCRIPTION,
}

sealed interface EditorStatus {
    data object Idle : EditorStatus
    data object Saving : EditorStatus
    data object Saved : EditorStatus
    data class ValidationError(val field: EditorField, val message: String) : EditorStatus
    data object SaveFailed : EditorStatus
}

data class EditorState(
    val amountInput: String = "",
    val descriptionInput: String = "",
    val selectedType: TransactionType = TransactionType.EXPENSE,
    val status: EditorStatus = EditorStatus.Idle,
)

sealed interface EditorIntent {
    data class AmountChanged(val value: String) : EditorIntent
    data class DescriptionChanged(val value: String) : EditorIntent
    data class TypeSelected(val type: TransactionType) : EditorIntent
    data object Save : EditorIntent
}

class EditorViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {

    private val mutableState = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = mutableState.asStateFlow()

    fun onIntent(intent: EditorIntent) {
        when (intent) {
            EditorIntent.Save -> save()

            is EditorIntent.AmountChanged -> updateWhileNotSaving {
                it.copy(amountInput = intent.value, status = EditorStatus.Idle)
            }

            is EditorIntent.DescriptionChanged -> updateWhileNotSaving {
                it.copy(descriptionInput = intent.value, status = EditorStatus.Idle)
            }

            is EditorIntent.TypeSelected -> updateWhileNotSaving {
                it.copy(selectedType = intent.type, status = EditorStatus.Idle)
            }
        }
    }

    private fun updateWhileNotSaving(transform: (EditorState) -> EditorState) {
        if (mutableState.value.status == EditorStatus.Saving) return
        mutableState.update(transform)
    }

    private fun save() {
        val current = mutableState.value
        if (current.status == EditorStatus.Saving) return

        val parsedAmount = current.amountInput.trim().toIntOrNull()
        val trimmedDescription = current.descriptionInput.trim()

        when {
            parsedAmount == null || parsedAmount <= 0 -> {
                mutableState.update {
                    it.copy(
                        status = EditorStatus.ValidationError(
                            field = EditorField.AMOUNT,
                            message = "Введите корректную сумму больше 0",
                        ),
                    )
                }
            }

            trimmedDescription.isEmpty() -> {
                mutableState.update {
                    it.copy(
                        status = EditorStatus.ValidationError(
                            field = EditorField.DESCRIPTION,
                            message = "Введите описание операции",
                        ),
                    )
                }
            }

            else -> {
                mutableState.update { it.copy(status = EditorStatus.Saving) }
                val transaction = Transaction(
                    amount = parsedAmount.toLong(),
                    type = current.selectedType,
                    description = trimmedDescription,
                )
                viewModelScope.launch {
                    try {
                        repository.add(transaction)
                        mutableState.update { it.copy(status = EditorStatus.Saved) }
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (@Suppress("TooGenericExceptionCaught") _: Exception) {
                        mutableState.update { it.copy(status = EditorStatus.SaveFailed) }
                    }
                }
            }
        }
    }

    companion object {
        fun factory(repository: TransactionRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = EditorViewModel(repository) as T
        }
    }
}
