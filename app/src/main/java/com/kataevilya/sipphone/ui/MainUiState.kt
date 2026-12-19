package com.kataevilya.sipphone.ui

import com.kataevilya.sipphone.domain.model.ActiveCall
import com.kataevilya.sipphone.domain.model.CallRecord
import com.kataevilya.sipphone.domain.model.Contact
import com.kataevilya.sipphone.domain.model.FavoriteContact
import com.kataevilya.sipphone.domain.model.RegistrationStatus
import com.kataevilya.sipphone.domain.model.SipAccount

enum class HomeTab(val title: String) {
    Favorites("Избранное"),
    Recents("Недавние"),
    Contacts("Контакты"),
}

sealed interface MainEvent {
    data object RequestMicPermission : MainEvent
    data object RequestContactsPermission : MainEvent
    data class Message(val text: String) : MainEvent
}

data class MainUiState(
    val selectedTab: HomeTab = HomeTab.Favorites,
    val searchQuery: String = "",
    val registration: RegistrationStatus = RegistrationStatus(),
    val contacts: List<Contact> = emptyList(),
    val recents: List<CallRecord> = emptyList(),
    val favorites: List<FavoriteContact> = emptyList(),
    val activeCall: ActiveCall? = null,
    val authDraft: SipAccount = SipAccount(),
    val showAuth: Boolean = true,
    val hasContactsPermission: Boolean = false,
)
