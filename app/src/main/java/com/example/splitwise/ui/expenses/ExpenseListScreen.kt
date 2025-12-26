package com.example.splitwise.ui.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.splitwise.domain.model.BalanceSummary
import com.example.splitwise.domain.model.Expense

@Composable
fun ExpenseListScreen(
    state: ExpenseListUiState,
    onAddExpense: () -> Unit,
    onEditExpense: (Expense) -> Unit = {},
    onDelete: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Expenses", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onAddExpense) { Text("Add") }
        }

        if (state.expenses.isEmpty() && !state.isLoading) {
            Text(
                text = "No expenses yet. Add your first expense!",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 32.dp)
            )
        }

        state.expenses.forEach { expense ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(expense.description, style = MaterialTheme.typography.titleMedium)
                    Text("${expense.amount}")
                }
                Button(onClick = { onEditExpense(expense) }) { Text("Edit") }
                Button(onClick = { onDelete(expense.id) }) { Text("Delete") }
            }
        }
        Text("Balances", style = MaterialTheme.typography.titleMedium)
        state.balances.forEach { balance -> BalanceRow(balance) }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun BalanceRow(balance: BalanceSummary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(balance.userId, style = MaterialTheme.typography.bodyMedium)
        Text("Owes: ${balance.amountOwed} | Due: ${balance.amountDue}")
    }
}
