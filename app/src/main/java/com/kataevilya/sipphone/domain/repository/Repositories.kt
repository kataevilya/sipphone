package com.kataevilya.sipphone.domain.repository

import com.kataevilya.sipphone.domain.model.CallRecord
import com.kataevilya.sipphone.domain.model.Contact
import com.kataevilya.sipphone.domain.model.SipAccount
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** Emits the saved account only while auto-connect is enabled. */
    val savedAccount: Flow<SipAccount?>

    /** Returns saved non-secret fields (no password) to prefill the login form. */
    suspend fun readDraft(): SipAccount

    suspend fun saveAccount(account: SipAccount)

    /** Removes the password and disables auto-connect but keeps non-secret fields. */
    suspend fun clearCredentials()
}

interface CallHistoryRepository {
    val recents: Flow<List<CallRecord>>
    suspend fun add(record: CallRecord)
    suspend fun clear()
}

interface ContactsRepository {
    fun isPermissionGranted(): Boolean
    suspend fun loadContacts(): List<Contact>
}
