package com.personal.textingapp.data

import kotlinx.coroutines.flow.Flow

class ContactRepository(private val contactDao: ContactDao) {
    val allContacts: Flow<List<Contact>> = contactDao.getAllContacts()
    val allGroups: Flow<List<Group>> = contactDao.getAllGroups()

    suspend fun insertContact(contact: Contact): Long {
        return contactDao.insertContact(contact)
    }

    suspend fun insertGroup(group: Group): Long {
        return contactDao.insertGroup(group)
    }

    suspend fun addContactToGroup(contactId: Long, groupId: Long) {
        contactDao.insertContactGroupCrossRef(ContactGroupCrossRef(contactId, groupId))
    }

    suspend fun deleteContact(contactId: Long) {
        contactDao.deleteContactAndAssociations(contactId)
    }

    suspend fun deleteGroup(groupId: Long) {
        contactDao.deleteGroupAndAssociations(groupId)
    }

    fun getContactsInGroup(groupId: Long): Flow<List<GroupWithContacts>> {
        return contactDao.getContactsInGroup(groupId)
    }
}
