package com.example.splitwise.ui.balance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.splitwise.domain.model.BalanceSummary

@Composable
fun BalanceScreen(state: BalanceUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Balances", style = MaterialTheme.typography.headlineSmall)

        if (state.balances.isEmpty() && !state.isLoading) {
            Text(
                text = "No balances to show. Add expenses to see who owes what.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 32.dp)
            )
        }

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
        Text("Owes ${balance.amountOwed} | Owed ${balance.amountDue}")
    }
}
