package com.kataevilya.sipphone.domain.model

enum class SipTransport(val title: String) {
    UDP("UDP"),
    TCP("TCP"),
    TLS("TLS"),
}

data class SipAccount(
    val username: String = "",
    val password: String = "",
    val domain: String = "",
    val port: String = "5060",
    val transport: SipTransport = SipTransport.UDP,
)

enum class RegistrationPhase {
    Disconnected,
    Registering,
    Registered,
    Failed,
}

data class RegistrationStatus(
    val phase: RegistrationPhase = RegistrationPhase.Disconnected,
    val message: String = "",
)

enum class CallDirection {
    Incoming,
    Outgoing,
}

enum class ActiveCallStatus {
    Incoming,
    Dialing,
    Active,
    Held,
}

data class ActiveCall(
    val id: String,
    val number: String,
    val remoteName: String? = null,
    val direction: CallDirection,
    val status: ActiveCallStatus,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val connectedAtElapsedRealtimeMs: Long? = null,
)

enum class CallRecordType {
    Incoming,
    Outgoing,
    Missed,
}

data class CallRecord(
    val id: String,
    val number: String,
    val displayName: String? = null,
    val type: CallRecordType,
    val timestamp: Long,
    val durationSeconds: Int = 0,
)

data class Contact(
    val id: Long,
    val name: String,
    val number: String,
    val starred: Boolean = false,
)

data class FavoriteContact(
    val contact: Contact,
    val callCount: Int,
)
