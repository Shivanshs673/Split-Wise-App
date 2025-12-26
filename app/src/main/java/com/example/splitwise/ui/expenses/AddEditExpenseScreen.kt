package com.example.splitwise.ui.expenses

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.splitwise.domain.model.ExpenseSplitType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditExpenseScreen(
    state: AddEditExpenseUiState,
    onAmountChange: (Double) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSplitTypeChange: (ExpenseSplitType) -> Unit = {},
    onPayerChange: (String) -> Unit = {},
    onDateChange: (Long) -> Unit = {},
    onSave: () -> Unit,
    onDismissed: () -> Unit
) {
    var amountText by remember(state.amount) { mutableStateOf(state.amount.toString()) }
    var description by remember(state.description) { mutableStateOf(state.description) }
    var expandedSplitType by remember { mutableStateOf(false) }
    var selectedDate by remember(state.date) { mutableStateOf(state.date) }
    var amountError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    val isFormValid = state.amount > 0 && description.isNotBlank() && state.payerId.isNotBlank() && amountError == null

    LaunchedEffect(state.completed) {
        if (state.completed) onDismissed()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (state.id == null) "Add Expense" else "Edit Expense",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = amountText,
            onValueChange = {
                amountText = it
                val amount = it.toDoubleOrNull()
                if (amount != null) {
                    onAmountChange(amount)
                    amountError = if (amount <= 0) "Amount must be greater than 0" else null
                } else {
                    amountError = "Invalid amount"
                }
            },
            label = { Text("Amount") },
            isError = amountError != null,
            supportingText = amountError?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = {
                description = it
                onDescriptionChange(it)
            },
            label = { Text("Description") },
            isError = description.isBlank() && description.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        )

        // Split Type Dropdown
        ExposedDropdownMenuBox(
            expanded = expandedSplitType,
            onExpandedChange = { expandedSplitType = !expandedSplitType }
        ) {
            OutlinedTextField(
                value = state.splitType.toString(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Split Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSplitType) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expandedSplitType,
                onDismissRequest = { expandedSplitType = false }
            ) {
                ExpenseSplitType.values().forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type.toString()) },
                        onClick = {
                            onSplitTypeChange(type)
                            expandedSplitType = false
                        }
                    )
                }
            }
        }

        // Date Picker
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Date: ${dateFormatter.format(Date(selectedDate))}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = {
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = selectedDate
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        val newCalendar = Calendar.getInstance()
                        newCalendar.set(year, month, dayOfMonth)
                        selectedDate = newCalendar.timeInMillis
                        onDateChange(selectedDate)
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            }) {
                Text("Change Date")
            }
        }

        // Payer Selection (simplified - in real app would be dropdown of group members)
        OutlinedTextField(
            value = state.payerId,
            onValueChange = onPayerChange,
            label = { Text("Payer ID") },
            placeholder = { Text("Enter user ID who paid") },
            modifier = Modifier.fillMaxWidth()
        )

        // Participants note
        Text(
            text = "Participants: ${state.participants.size}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = onSave,
            enabled = !state.isSaving && isFormValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }
    }
}
