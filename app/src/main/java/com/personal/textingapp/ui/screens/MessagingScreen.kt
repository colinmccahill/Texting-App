package com.personal.textingapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.personal.textingapp.data.ContactViewModel

@Composable
fun MessagingSection(viewModel: ContactViewModel, hasPermission: Boolean) {
    var message by remember { mutableStateOf("") }
    var groupIdToSend by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column {
        Text("Send BCC Message", style = MaterialTheme.typography.headlineSmall)
        TextField(
            value = groupIdToSend,
            onValueChange = { groupIdToSend = it },
            label = { Text("Group ID") },
            modifier = Modifier.fillMaxWidth()
        )
        TextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Message") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        Button(
            onClick = {
                if (hasPermission) {
                    val id = groupIdToSend.toLongOrNull()
                    if (id != null) {
                        viewModel.sendBccMessageToGroup(id, message)
                        Toast.makeText(context, "Sending message to group...", Toast.LENGTH_SHORT).show()
                        message = ""
                    } else {
                        Toast.makeText(context, "Invalid Group ID", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "SMS Permission required", Toast.LENGTH_SHORT).show()
                }
            },
            enabled = message.isNotBlank() && groupIdToSend.isNotBlank(),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Send to Group")
        }
    }
}
