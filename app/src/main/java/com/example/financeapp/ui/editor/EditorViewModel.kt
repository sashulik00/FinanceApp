package com.example.financeapp.ui.editor

import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val EDITOR_LOG_TAG = "EditorViewModel"

internal data class EditorState(
    val amountText: String = "",
    val descriptionText: String = "",
    val type: TransactionType = TransactionType.INCOME,
    val status: EditorStatus = EditorStatus.EDITING,
    val amountError: Boolean = false,
    val descriptionError: Boolean = false,
) {
    val isSaving: Boolean
        get() = status == EditorStatus.SAVING
}

internal enum class EditorStatus {
    EDITING,
    SAVING,
    SAVED,
    SAVE_FAILED,
}

internal sealed interface EditorIntent {
    data class AmountChanged(val text: String) : EditorIntent
    data class DescriptionChanged(val text: String) : EditorIntent
    data class TypeSelected(val type: TransactionType) : EditorIntent
    object Save : EditorIntent
}

internal class EditorViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = mutableState.asStateFlow()

    fun onIntent(intent: EditorIntent) {
        when (intent) {
            is EditorIntent.AmountChanged -> mutableState.value = mutableState.value.copy(
                amountText = intent.text,
                amountError = false,
            )

            is EditorIntent.DescriptionChanged -> mutableState.value = mutableState.value.copy(
                descriptionText = intent.text,
                descriptionError = false,
            )

            is EditorIntent.TypeSelected -> mutableState.value = mutableState.value.copy(
                type = intent.type,
            )

            EditorIntent.Save -> save()
        }
    }

    private fun save() {
        val state = mutableState.value
        if (state.isSaving) return

        val description = state.descriptionText.trim()
        val amount = state.amountText.trim().toIntOrNull()

        val nextState = when {
            amount == null || amount <= 0 -> state.copy(amountError = true)

            description.isEmpty() -> state.copy(descriptionError = true)

            else -> {
                saveToRepository(
                    Transaction(
                        amount = amount,
                        type = state.type,
                        description = description,
                    ),
                )
                return
            }
        }
        mutableState.value = nextState
    }

    private fun saveToRepository(transaction: Transaction) {
        mutableState.value = mutableState.value.copy(status = EditorStatus.SAVING)
        viewModelScope.launch {
            try {
                repository.add(transaction)
                mutableState.value = mutableState.value.copy(status = EditorStatus.SAVED)
            } catch (error: IllegalStateException) {
                Log.e(EDITOR_LOG_TAG, "Could not save transaction", error)
                mutableState.value = mutableState.value.copy(status = EditorStatus.SAVE_FAILED)
            } catch (error: SQLiteException) {
                Log.e(EDITOR_LOG_TAG, "Could not save transaction", error)
                mutableState.value = mutableState.value.copy(status = EditorStatus.SAVE_FAILED)
            }
        }
    }
}
