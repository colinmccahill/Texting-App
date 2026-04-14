package com.personal.textingapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.personal.textingapp.data.ContactViewModel

@Composable
fun GroupManagement(viewModel: ContactViewModel) {
    var groupName by remember { mutableStateOf("") }
    val groups by viewModel.allGroups.collectAsState(initial = emptyList())
    var pendingDeleteGroupId by remember { mutableStateOf<Long?>(null) }
    var pendingDeleteGroupName by remember { mutableStateOf("") }
    
    var contactIdInput by remember { mutableStateOf("") }
    var groupIdInput by remember { mutableStateOf("") }

    Column {
        Text("Groups", style = MaterialTheme.typography.headlineSmall)
        TextField(
            value = groupName,
            onValueChange = { groupName = it },
            label = { Text("Group Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (groupName.isNotBlank()) {
                    viewModel.addGroup(groupName)
                    groupName = ""
                }
            },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Create Group")
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text("Available Groups:", style = MaterialTheme.typography.titleSmall)
        Box(modifier = Modifier.heightIn(max = 100.dp)) {
            LazyColumn {
                items(groups) { group ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ID: ${group.id} - ${group.name}",
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                pendingDeleteGroupId = group.id
                                pendingDeleteGroupName = group.name
                            }
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Add Contact to Group", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = contactIdInput,
                onValueChange = { contactIdInput = it },
                label = { Text("Contact ID") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            TextField(
                value = groupIdInput,
                onValueChange = { groupIdInput = it },
                label = { Text("Group ID") },
                modifier = Modifier.weight(1f)
            )
        }
        Button(
            onClick = {
                val cId = contactIdInput.toLongOrNull()
                val gId = groupIdInput.toLongOrNull()
                if (cId != null && gId != null) {
                    viewModel.addContactToGroup(cId, gId)
                    contactIdInput = ""
                    groupIdInput = ""
                }
            },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Add to Group")
        }
    }

    if (pendingDeleteGroupId != null) {
        AlertDialog(
            onDismissRequest = {
                pendingDeleteGroupId = null
                pendingDeleteGroupName = ""
            },
            title = { Text("Delete Group") },
            text = { Text("Are you sure you want to delete group $pendingDeleteGroupName?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteGroupId?.let { viewModel.deleteGroup(it) }
                        pendingDeleteGroupId = null
                        pendingDeleteGroupName = ""
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingDeleteGroupId = null
                        pendingDeleteGroupName = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
