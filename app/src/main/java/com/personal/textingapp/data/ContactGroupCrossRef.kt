package com.personal.textingapp.data

import androidx.room.Entity

@Entity(primaryKeys = ["contactId", "groupId"])
data class ContactGroupCrossRef(
    val contactId: Long,
    val groupId: Long
)
