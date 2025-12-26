package com.example.splitwise.ui.groups

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.splitwise.domain.model.Group

@Composable
fun GroupListScreen(
    state: GroupListUiState,
    onCreateGroup: (String) -> Unit,
    onOpenGroup: (Group) -> Unit,
    onLeaveGroup: (String) -> Unit = {},
    onInviteMember: (String, String) -> Unit = { _, _ -> }
) {
    var newGroupName by remember { mutableStateOf("") }
    var inviteEmail by remember { mutableStateOf("") }
    var selectedGroupForInvite by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Groups", style = MaterialTheme.typography.headlineMedium)
        if (state.error != null) {
            Text(state.error, color = MaterialTheme.colorScheme.error)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = newGroupName,
                onValueChange = { newGroupName = it },
                label = { Text("New group") },
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                if (newGroupName.isNotBlank()) {
                    onCreateGroup(newGroupName)
                    newGroupName = ""
                }
            }, modifier = Modifier.semantics { contentDescription = "Create new group" }) {
                Text("Create")
            }
        }

        // Invite section
        if (selectedGroupForInvite != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = inviteEmail,
                    onValueChange = { inviteEmail = it },
                    label = { Text("Email to invite") },
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    if (inviteEmail.isNotBlank() && selectedGroupForInvite != null) {
                        onInviteMember(selectedGroupForInvite!!, inviteEmail)
                        inviteEmail = ""
                        selectedGroupForInvite = null
                    }
                }) {
                    Text("Send")
                }
                TextButton(onClick = {
                    selectedGroupForInvite = null
                    inviteEmail = ""
                }) {
                    Text("Cancel")
                }
            }
        }

        // Empty state
        if (state.groups.isEmpty() && !state.isLoading) {
            Text(
                text = "No groups yet. Create one to get started!",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 32.dp)
            )
        }

        state.groups.forEach { group ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenGroup(group) }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(group.name, style = MaterialTheme.typography.titleMedium)
                    Text("Members: ${group.members.size}", style = MaterialTheme.typography.bodySmall)
                }
                Column {
                    OutlinedButton(
                        onClick = { selectedGroupForInvite = group.id },
                        modifier = Modifier.semantics { contentDescription = "Invite member to ${group.name}" }
                    ) {
                        Text("Invite")
                    }
                    TextButton(
                        onClick = { onLeaveGroup(group.id) },
                        modifier = Modifier.semantics { contentDescription = "Leave ${group.name}" }
                    ) {
                        Text("Leave", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
