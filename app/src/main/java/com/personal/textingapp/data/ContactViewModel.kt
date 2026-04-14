package com.personal.textingapp.data

import android.app.Application
import android.telephony.SmsManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ContactViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ContactRepository
    val allContacts: Flow<List<Contact>>
    val allGroups: Flow<List<Group>>

    init {
        val contactDao = AppDatabase.getDatabase(application).contactDao()
        repository = ContactRepository(contactDao)
        allContacts = repository.allContacts
        allGroups = repository.allGroups
    }

    fun addContact(name: String, phoneNumber: String) {
        viewModelScope.launch {
            repository.insertContact(Contact(name = name, phoneNumber = phoneNumber))
        }
    }

    fun addGroup(name: String) {
        viewModelScope.launch {
            repository.insertGroup(Group(name = name))
        }
    }

    fun addContactToGroup(contactId: Long, groupId: Long) {
        viewModelScope.launch {
            repository.addContactToGroup(contactId, groupId)
        }
    }

    fun deleteContact(contactId: Long) {
        viewModelScope.launch {
            repository.deleteContact(contactId)
        }
    }

    fun deleteGroup(groupId: Long) {
        viewModelScope.launch {
            repository.deleteGroup(groupId)
        }
    }

    fun sendBccMessageToGroup(groupId: Long, message: String) {
        viewModelScope.launch {
            val groupWithContactsList = repository.getContactsInGroup(groupId).first()
            if (groupWithContactsList.isNotEmpty()) {
                val contacts = groupWithContactsList[0].contacts
                sendBccMessage(contacts, message)
            }
        }
    }

    private fun sendBccMessage(contacts: List<Contact>, message: String) {
        val smsManager = getApplication<Application>().getSystemService(SmsManager::class.java)
        for (contact in contacts) {
            try {
                // For long messages, use divideMessage and sendMultipartTextMessage
                val parts = smsManager.divideMessage(message)
                if (parts.size > 1) {
                    smsManager.sendMultipartTextMessage(contact.phoneNumber, null, parts, null, null)
                } else {
                    smsManager.sendTextMessage(contact.phoneNumber, null, message, null, null)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
