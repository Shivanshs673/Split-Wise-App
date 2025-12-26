package com.example.splitwise.ui.settlement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettlePaymentScreen(
    state: SettlementUiState,
    onSettle: (fromUser: String, toUser: String, amount: Double) -> Unit
) {
    val (fromUser, setFromUser) = remember { mutableStateOf("") }
    val (toUser, setToUser) = remember { mutableStateOf("") }
    val (amount, setAmount) = remember { mutableStateOf("0.0") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settle payment", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = fromUser,
            onValueChange = setFromUser,
            label = { Text("From user id") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = toUser,
            onValueChange = setToUser,
            label = { Text("To user id") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = amount,
            onValueChange = setAmount,
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { amount.toDoubleOrNull()?.let { onSettle(fromUser, toUser, it) } }) {
            Text("Mark settled")
        }
        state.settlements.forEach { settlement ->
            Text("${settlement.fromUserId} -> ${settlement.toUserId}: ${settlement.amount}")
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}
