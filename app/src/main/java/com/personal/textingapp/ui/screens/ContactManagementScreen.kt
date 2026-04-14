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
fun ContactManagement(viewModel: ContactViewModel) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    val contacts by viewModel.allContacts.collectAsState(initial = emptyList())
    var pendingDeleteContactId by remember { mutableStateOf<Long?>(null) }
    var pendingDeleteContactName by remember { mutableStateOf("") }

    Column {
        Text("Contacts", style = MaterialTheme.typography.headlineSmall)
        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )
        TextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (name.isNotBlank() && phone.isNotBlank()) {
                    viewModel.addContact(name, phone)
                    name = ""
                    phone = ""
                }
            },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Save Contact")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        Text("Saved Contacts:", style = MaterialTheme.typography.titleSmall)
        Box(modifier = Modifier.heightIn(max = 150.dp)) {
            LazyColumn {
                items(contacts) { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ID: ${contact.id} - ${contact.name} (${contact.phoneNumber})",
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                pendingDeleteContactId = contact.id
                                pendingDeleteContactName = contact.name
                            }
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }

    if (pendingDeleteContactId != null) {
        AlertDialog(
            onDismissRequest = {
                pendingDeleteContactId = null
                pendingDeleteContactName = ""
            },
            title = { Text("Delete Contact") },
            text = { Text("Are you sure you want to delete $pendingDeleteContactName?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteContactId?.let { viewModel.deleteContact(it) }
                        pendingDeleteContactId = null
                        pendingDeleteContactName = ""
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingDeleteContactId = null
                        pendingDeleteContactName = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
