package com.personal.textingapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ContactDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertContact(contact: Contact): Long

    @Query("SELECT * FROM contacts ORDER BY id ASC")
    abstract fun getAllContacts(): Flow<List<Contact>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertGroup(group: Group): Long

    @Query("SELECT * FROM groups ORDER BY id ASC")
    abstract fun getAllGroups(): Flow<List<Group>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertContactGroupCrossRef(crossRef: ContactGroupCrossRef)

    @Query("DELETE FROM ContactGroupCrossRef WHERE contactId = :contactId")
    protected abstract suspend fun deleteCrossRefsForContact(contactId: Long)

    @Query("DELETE FROM ContactGroupCrossRef WHERE groupId = :groupId")
    protected abstract suspend fun deleteCrossRefsForGroup(groupId: Long)

    @Query("DELETE FROM contacts WHERE id = :contactId")
    protected abstract suspend fun deleteContactById(contactId: Long)

    @Query("DELETE FROM groups WHERE id = :groupId")
    protected abstract suspend fun deleteGroupById(groupId: Long)

    @Query("SELECT * FROM contacts ORDER BY id ASC")
    protected abstract suspend fun getAllContactsSnapshot(): List<Contact>

    @Query("UPDATE contacts SET id = :newId WHERE id = :oldId")
    protected abstract suspend fun updateContactId(oldId: Long, newId: Long)

    @Query("UPDATE ContactGroupCrossRef SET contactId = :newId WHERE contactId = :oldId")
    protected abstract suspend fun updateCrossRefContactId(oldId: Long, newId: Long)

    @Query("UPDATE sqlite_sequence SET seq = :value WHERE name = 'contacts'")
    protected abstract suspend fun updateContactSequence(value: Long)

    @Query("SELECT * FROM groups ORDER BY id ASC")
    protected abstract suspend fun getAllGroupsSnapshot(): List<Group>

    @Query("UPDATE groups SET id = :newId WHERE id = :oldId")
    protected abstract suspend fun updateGroupId(oldId: Long, newId: Long)

    @Query("UPDATE ContactGroupCrossRef SET groupId = :newId WHERE groupId = :oldId")
    protected abstract suspend fun updateCrossRefGroupId(oldId: Long, newId: Long)

    @Query("UPDATE sqlite_sequence SET seq = :value WHERE name = 'groups'")
    protected abstract suspend fun updateGroupSequence(value: Long)

    @Query("SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'sqlite_sequence'")
    protected abstract suspend fun hasSqliteSequenceTable(): Int

    @Transaction
    open suspend fun deleteContactAndAssociations(contactId: Long) {
        deleteCrossRefsForContact(contactId)
        deleteContactById(contactId)
        reindexContacts()
    }

    @Transaction
    open suspend fun deleteGroupAndAssociations(groupId: Long) {
        deleteCrossRefsForGroup(groupId)
        deleteGroupById(groupId)
        reindexGroups()
    }

    @Transaction
    protected open suspend fun reindexContacts() {
        val contacts = getAllContactsSnapshot()
        val remapped = mutableListOf<Pair<Long, Long>>()

        contacts.forEachIndexed { index, contact ->
            val expectedId = (index + 1).toLong()
            if (contact.id != expectedId) {
                remapped.add(contact.id to expectedId)
            }
        }

        if (remapped.isEmpty()) return

        remapped.forEach { (oldId, _) ->
            val tempId = -oldId
            updateCrossRefContactId(oldId, tempId)
            updateContactId(oldId, tempId)
        }

        remapped.forEach { (oldId, newId) ->
            val tempId = -oldId
            updateContactId(tempId, newId)
            updateCrossRefContactId(tempId, newId)
        }

        if (hasSqliteSequenceTable() > 0) {
            updateContactSequence(contacts.size.toLong())
        }
    }

    @Transaction
    protected open suspend fun reindexGroups() {
        val groups = getAllGroupsSnapshot()
        val remapped = mutableListOf<Pair<Long, Long>>()

        groups.forEachIndexed { index, group ->
            val expectedId = (index + 1).toLong()
            if (group.id != expectedId) {
                remapped.add(group.id to expectedId)
            }
        }

        if (remapped.isEmpty()) return

        remapped.forEach { (oldId, _) ->
            val tempId = -oldId
            updateCrossRefGroupId(oldId, tempId)
            updateGroupId(oldId, tempId)
        }

        remapped.forEach { (oldId, newId) ->
            val tempId = -oldId
            updateGroupId(tempId, newId)
            updateCrossRefGroupId(tempId, newId)
        }

        if (hasSqliteSequenceTable() > 0) {
            updateGroupSequence(groups.size.toLong())
        }
    }

    @Transaction
    @Query("SELECT * FROM groups WHERE id = :groupId")
    abstract fun getContactsInGroup(groupId: Long): Flow<List<GroupWithContacts>>

    @Transaction
    @Query("SELECT * FROM contacts WHERE id = :contactId")
    abstract fun getGroupsForContact(contactId: Long): Flow<List<ContactWithGroups>>
}

data class GroupWithContacts(
    @Embedded val group: Group,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = ContactGroupCrossRef::class,
            parentColumn = "groupId",
            entityColumn = "contactId"
        )
    )
    val contacts: List<Contact>
)

data class ContactWithGroups(
    @Embedded val contact: Contact,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = ContactGroupCrossRef::class,
            parentColumn = "contactId",
            entityColumn = "groupId"
        )
    )
    val groups: List<Group>
)
