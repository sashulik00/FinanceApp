@file:Suppress("FunctionNaming")

package com.example.financeapp.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.domain.TransactionType

@Composable
internal fun EditorScreen(state: EditorState, onIntent: (EditorIntent) -> Unit, onBack: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TextButton(
                onClick = onBack,
                enabled = !state.isSaving,
            ) {
                Text(text = stringResource(R.string.editor_back))
            }
            Text(
                text = stringResource(R.string.editor_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            TransactionTypeChips(state = state, onIntent = onIntent)
            TransactionFields(state = state, onIntent = onIntent)
            if (state.status == EditorStatus.SAVE_FAILED) {
                Text(
                    text = stringResource(R.string.editor_save_failed),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Button(
                onClick = { onIntent(EditorIntent.Save) },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (state.isSaving) {
                        stringResource(R.string.editor_saving)
                    } else {
                        stringResource(R.string.editor_save)
                    },
                )
            }
        }
    }
}

@Composable
private fun TransactionTypeChips(state: EditorState, onIntent: (EditorIntent) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FilterChip(
            selected = state.type == TransactionType.INCOME,
            enabled = !state.isSaving,
            onClick = { onIntent(EditorIntent.TypeSelected(TransactionType.INCOME)) },
            label = { Text(text = stringResource(R.string.editor_type_income)) },
        )
        FilterChip(
            selected = state.type == TransactionType.EXPENSE,
            enabled = !state.isSaving,
            onClick = { onIntent(EditorIntent.TypeSelected(TransactionType.EXPENSE)) },
            label = { Text(text = stringResource(R.string.editor_type_expense)) },
        )
    }
}

@Composable
private fun TransactionFields(state: EditorState, onIntent: (EditorIntent) -> Unit) {
    OutlinedTextField(
        value = state.amountText,
        onValueChange = { onIntent(EditorIntent.AmountChanged(it)) },
        label = { Text(text = stringResource(R.string.editor_amount)) },
        isError = state.amountError,
        supportingText = {
            if (state.amountError) {
                Text(text = stringResource(R.string.editor_amount_error))
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        enabled = !state.isSaving,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = state.descriptionText,
        onValueChange = { onIntent(EditorIntent.DescriptionChanged(it)) },
        label = { Text(text = stringResource(R.string.editor_description)) },
        isError = state.descriptionError,
        supportingText = {
            if (state.descriptionError) {
                Text(text = stringResource(R.string.editor_description_error))
            }
        },
        singleLine = true,
        enabled = !state.isSaving,
        modifier = Modifier.fillMaxWidth(),
    )
}
