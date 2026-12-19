package com.kataevilya.sipphone

import android.content.Context
import com.kataevilya.sipphone.data.auth.AuthRepositoryImpl
import com.kataevilya.sipphone.data.contacts.ContactsRepositoryImpl
import com.kataevilya.sipphone.data.recents.RecentsRepositoryImpl
import com.kataevilya.sipphone.data.sip.CallNotifications
import com.kataevilya.sipphone.data.sip.SipManager
import com.kataevilya.sipphone.domain.repository.AuthRepository
import com.kataevilya.sipphone.domain.repository.CallHistoryRepository
import com.kataevilya.sipphone.domain.repository.ContactsRepository

/** Manual dependency container: one instance per application process. */
class AppContainer(context: Context) {
    val authRepository: AuthRepository = AuthRepositoryImpl(context)
    val recentsRepository: CallHistoryRepository = RecentsRepositoryImpl(context)
    val contactsRepository: ContactsRepository = ContactsRepositoryImpl(context)
    val sipManager: SipManager

    init {
        CallNotifications.ensureChannels(context)
        sipManager = SipManager(context)
    }
}
