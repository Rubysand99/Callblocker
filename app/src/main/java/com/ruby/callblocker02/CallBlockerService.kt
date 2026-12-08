package com.ruby.callblocker02

import android.net.Uri
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallScreeningService

class CallBlockerService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val allow = CallResponse.Builder().build()

        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(callDetails, allow)
            return
        }

        val prefs = Prefs(this)
        val number = callDetails.handle?.schemeSpecificPart.orEmpty()

        val block = prefs.enabled &&
            NumberRules.shouldBlock(number, prefs.allowList) &&
            !(prefs.allowContacts && isInContacts(number))

        if (block) {
            prefs.addLog(number)
            respondToCall(
                callDetails,
                CallResponse.Builder()
                    .setDisallowCall(true)
                    .setRejectCall(true)
                    .setSkipNotification(true)
                    .build()
            )
        } else {
            respondToCall(callDetails, allow)
        }
    }

    private fun isInContacts(number: String): Boolean {
        if (number.isEmpty()) return false
        return try {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(number)
            )
            contentResolver.query(
                uri, arrayOf(ContactsContract.PhoneLookup._ID), null, null, null
            )?.use { it.count > 0 } ?: false
        } catch (e: SecurityException) {
            false // chưa cấp quyền danh bạ
        }
    }
}
