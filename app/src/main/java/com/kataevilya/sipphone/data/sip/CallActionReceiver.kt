package com.kataevilya.sipphone.data.sip

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.kataevilya.sipphone.SipPhoneApplication

/** Handles "Answer" and "Decline" actions on the incoming call notification. */
class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? SipPhoneApplication ?: return
        val manager = app.container.sipManager
        when (intent.action) {
            CallNotifications.ACTION_ACCEPT_CALL -> manager.acceptCall()
            CallNotifications.ACTION_DECLINE_CALL -> manager.declineCall()
        }
    }
}
