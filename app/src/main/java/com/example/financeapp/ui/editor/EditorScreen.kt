package com.example.financeapp.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.domain.TransactionType

@Composable
@Suppress("FunctionNaming")
fun EditorScreen(state: EditorState, onIntent: (EditorIntent) -> Unit, modifier: Modifier = Modifier) {
    val isSaving = state.status == EditorStatus.Saving
    val validationError = state.status as? EditorStatus.ValidationError
    val amountError = validationError?.takeIf { it.field == EditorField.AMOUNT }?.message
    val descriptionError = validationError?.takeIf { it.field == EditorField.DESCRIPTION }?.message

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.editor_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            TypeSelectorRow(
                selectedType = state.selectedType,
                enabled = !isSaving,
                onSelect = { onIntent(EditorIntent.TypeSelected(it)) },
            )
            EditorFields(
                state = state,
                isSaving = isSaving,
                amountError = amountError,
                descriptionError = descriptionError,
                onIntent = onIntent,
            )
            if (state.status == EditorStatus.SaveFailed) {
                Text(
                    text = stringResource(R.string.editor_save_failed),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { onIntent(EditorIntent.Save) },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.editor_save))
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun TypeSelectorRow(selectedType: TransactionType, enabled: Boolean, onSelect: (TransactionType) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selectedType == TransactionType.EXPENSE,
            onClick = { onSelect(TransactionType.EXPENSE) },
            enabled = enabled,
            label = { Text(text = stringResource(R.string.editor_type_expense)) },
        )
        FilterChip(
            selected = selectedType == TransactionType.INCOME,
            onClick = { onSelect(TransactionType.INCOME) },
            enabled = enabled,
            label = { Text(text = stringResource(R.string.editor_type_income)) },
        )
    }
}

@Composable
@Suppress("FunctionNaming")
private fun EditorFields(
    state: EditorState,
    isSaving: Boolean,
    amountError: String?,
    descriptionError: String?,
    onIntent: (EditorIntent) -> Unit,
) {
    OutlinedTextField(
        value = state.amountInput,
        onValueChange = { onIntent(EditorIntent.AmountChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        enabled = !isSaving,
        singleLine = true,
        label = { Text(text = stringResource(R.string.editor_amount_label)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        isError = amountError != null,
        supportingText = amountError?.let { errorText -> { Text(text = errorText) } },
    )
    OutlinedTextField(
        value = state.descriptionInput,
        onValueChange = { onIntent(EditorIntent.DescriptionChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        enabled = !isSaving,
        singleLine = true,
        label = { Text(text = stringResource(R.string.editor_description_label)) },
        isError = descriptionError != null,
        supportingText = descriptionError?.let { errorText -> { Text(text = errorText) } },
    )
}
